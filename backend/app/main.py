from contextlib import asynccontextmanager

from fastapi import FastAPI

from . import models  # noqa: F401
from .applications import router as applications_router
from .auth import router as auth_router
from .database import Base, SessionLocal, engine
from .seed import seed_demo_users


@asynccontextmanager
async def lifespan(app: FastAPI):
    Base.metadata.create_all(bind=engine)
    with SessionLocal() as db:
        seed_demo_users(db)
    yield


app = FastAPI(title="InternshipApp API", version="0.1.0", lifespan=lifespan)

app.include_router(auth_router)
app.include_router(applications_router)


@app.get("/health")
def health():
    return {"status": "ok"}