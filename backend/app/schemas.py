from datetime import date, datetime

from pydantic import BaseModel, ConfigDict, Field, model_validator


class UserPublic(BaseModel):
    model_config = ConfigDict(from_attributes=True)

    id: int
    username: str
    role: str
    display_name: str


class LoginResponse(BaseModel):
    access_token: str
    token_type: str = "bearer"
    user: UserPublic


class ApplicationCreate(BaseModel):
    model_config = ConfigDict(str_strip_whitespace=True)

    company: str = Field(min_length=1, max_length=200)
    address: str = Field(min_length=1)
    start_date: date
    end_date: date

    @model_validator(mode="after")
    def validate_dates(self):
        if self.end_date < self.start_date:
            raise ValueError("结束日期不能早于开始日期")
        return self


class ApplicationReview(BaseModel):
    model_config = ConfigDict(str_strip_whitespace=True)

    approved: bool
    comment: str = ""


class ApplicationRead(BaseModel):
    model_config = ConfigDict(from_attributes=True)

    id: int
    student_id: int
    student_username: str
    student_name: str
    company: str
    address: str
    start_date: date
    end_date: date
    status: str
    teacher_id: int | None
    reviewed_by: str
    teacher_comment: str
    created_at: datetime
    reviewed_at: datetime | None