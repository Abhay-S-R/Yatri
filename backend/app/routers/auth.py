from fastapi import APIRouter, Depends, Request
from sqlalchemy.orm import Session

from app.config import Settings, get_settings
from app.db.connection import get_session
from app.schemas.auth import Credentials, LoginIn, TokenOut, UserOut
from app.services import auth as auth_service
from app.services.ratelimit import limiter

router = APIRouter(prefix="/auth", tags=["auth"])


def _client_key(request: Request) -> str:
    return request.client.host if request.client else "unknown"


@router.post("/register", response_model=UserOut, status_code=201)
def register(
    body: Credentials,
    request: Request,
    db: Session = Depends(get_session),
    settings: Settings = Depends(get_settings),
):
    limiter.check(f"register:{_client_key(request)}", settings.auth_rate_limit_per_minute, 60)
    user = auth_service.register(db, body.email, body.password)
    return UserOut(id=user.id, email=user.email_normalized, created_at=user.created_at)


@router.post("/login", response_model=TokenOut)
def login(
    body: LoginIn,
    request: Request,
    db: Session = Depends(get_session),
    settings: Settings = Depends(get_settings),
):
    limiter.check(f"login:{_client_key(request)}", settings.auth_rate_limit_per_minute, 60)
    user = auth_service.authenticate(db, body.email, body.password)
    return TokenOut(
        access_token=auth_service.issue_token(settings, user.id),
        expires_in=settings.access_token_minutes * 60,
    )
