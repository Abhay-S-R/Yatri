import uuid

from fastapi import Depends
from fastapi.security import HTTPAuthorizationCredentials, HTTPBearer
from sqlalchemy.orm import Session

from app.config import Settings, get_settings
from app.db.connection import get_session
from app.db.repositories import users as users_repo
from app.errors import ApiError
from app.services import auth as auth_service

_bearer = HTTPBearer(auto_error=False)


def get_current_user_id(
    creds: HTTPAuthorizationCredentials | None = Depends(_bearer),
    settings: Settings = Depends(get_settings),
    db: Session = Depends(get_session),
) -> uuid.UUID:
    """The only source of user identity: the verified JWT subject. Never a client-sent ID."""
    if creds is None or creds.scheme.lower() != "bearer":
        raise ApiError(401, "unauthorized", "Sign in required")
    user_id = auth_service.decode_subject(settings, creds.credentials)
    if users_repo.get_by_id(db, user_id) is None:
        raise ApiError(401, "invalid_token", "Invalid access token")
    return user_id
