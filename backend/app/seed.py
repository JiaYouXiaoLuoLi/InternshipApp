from sqlalchemy import select
from sqlalchemy.orm import Session

from .auth import hash_password
from .models import User

DEMO_USERS = [
    ("student01", "123456", "student", "学生甲"),
    ("teacher01", "123456", "teacher", "王老师"),
]


def seed_demo_users(db: Session) -> None:
    for username, password, role, display_name in DEMO_USERS:
        existing = db.scalar(select(User).where(User.username == username))
        if existing is None:
            db.add(
                User(
                    username=username,
                    password_hash=hash_password(password),
                    role=role,
                    display_name=display_name,
                )
            )
    db.commit()