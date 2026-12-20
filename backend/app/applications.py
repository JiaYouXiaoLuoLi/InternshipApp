from datetime import datetime, timezone

from fastapi import APIRouter, Depends, HTTPException, status
from sqlalchemy import select
from sqlalchemy.orm import Session

from .auth import get_current_user, require_student, require_teacher
from .database import get_db
from .models import InternshipApplication, User
from .schemas import ApplicationCreate, ApplicationRead, ApplicationReview

router = APIRouter(prefix="/applications", tags=["applications"])


@router.post("", response_model=ApplicationRead, status_code=status.HTTP_201_CREATED)
def create_application(
    payload: ApplicationCreate,
    current_user: User = Depends(require_student),
    db: Session = Depends(get_db),
):
    application = InternshipApplication(
        student_id=current_user.id,
        student_username=current_user.username,
        student_name=current_user.display_name,
        company=payload.company,
        address=payload.address,
        start_date=payload.start_date,
        end_date=payload.end_date,
    )
    db.add(application)
    db.commit()
    db.refresh(application)
    return application


@router.get("", response_model=list[ApplicationRead])
def list_applications(
    current_user: User = Depends(get_current_user),
    db: Session = Depends(get_db),
):
    query = select(InternshipApplication).order_by(InternshipApplication.id.desc())

    if current_user.role == "student":
        query = query.where(InternshipApplication.student_id == current_user.id)
    elif current_user.role != "teacher":
        raise HTTPException(
            status_code=status.HTTP_403_FORBIDDEN,
            detail="当前账号角色无权查看申请",
        )

    return list(db.scalars(query).all())


@router.patch("/{application_id}/review", response_model=ApplicationRead)
def review_application(
    application_id: int,
    payload: ApplicationReview,
    current_user: User = Depends(require_teacher),
    db: Session = Depends(get_db),
):
    application = db.get(InternshipApplication, application_id)
    if application is None:
        raise HTTPException(
            status_code=status.HTTP_404_NOT_FOUND,
            detail="申请不存在",
        )

    if application.status != "pending":
        raise HTTPException(
            status_code=status.HTTP_409_CONFLICT,
            detail="该申请已经审批过，不能重复审批",
        )

    application.status = "approved" if payload.approved else "rejected"
    application.teacher_id = current_user.id
    application.reviewed_by = current_user.display_name
    application.teacher_comment = payload.comment
    application.reviewed_at = datetime.now(timezone.utc)
    db.commit()
    db.refresh(application)
    return application