"""Password hashing (Argon2id) and short-lived HS256 access tokens."""

import uuid
from datetime import UTC, datetime, timedelta

import jwt
from argon2 import PasswordHasher
from argon2.exceptions import InvalidHashError, VerificationError
from sqlalchemy.orm import Session

from app.config import Settings
from app.db.models import User
from app.db.repositories import users as users_repo
from app.errors import ApiError

_hasher = PasswordHasher()  # argon2-cffi defaults to Argon2id
# Verified against when the email is unknown so response time doesn't reveal account existence.
_DUMMY_HASH = _hasher.hash("not-a-real-password")


def hash_password(password: str) -> str:
    return _hasher.hash(password)


def verify_password(password_hash: str, password: str) -> bool:
    try:
        return _hasher.verify(password_hash, password)
    except (VerificationError, InvalidHashError):
        return False


def register(db: Session, email: str, password: str) -> User:
    try:
        return users_repo.create(db, email, hash_password(password))
    except users_repo.DuplicateEmail as exc:
        raise ApiError(409, "email_taken", "An account with this email already exists") from exc


def authenticate(db: Session, email: str, password: str) -> User:
    user = users_repo.get_by_email(db, email)
    if user is None:
        verify_password(_DUMMY_HASH, password)
        raise ApiError(401, "invalid_credentials", "Email or password is incorrect")
    if not verify_password(user.password_hash, password):
        raise ApiError(401, "invalid_credentials", "Email or password is incorrect")
    return user


def issue_token(settings: Settings, user_id: uuid.UUID, now: datetime | None = None) -> str:
    now = now or datetime.now(UTC)
    payload = {
        "sub": str(user_id),
        "iss": settings.jwt_issuer,
        "iat": int(now.timestamp()),
        "exp": int((now + timedelta(minutes=settings.access_token_minutes)).timestamp()),
    }
    return jwt.encode(payload, settings.jwt_secret, algorithm=settings.jwt_algorithm)


def decode_subject(settings: Settings, token: str) -> uuid.UUID:
    try:
        payload = jwt.decode(
            token,
            settings.jwt_secret,
            algorithms=[settings.jwt_algorithm],
            issuer=settings.jwt_issuer,
            options={"require": ["exp", "sub", "iss"]},
        )
    except jwt.ExpiredSignatureError as exc:
        raise ApiError(401, "token_expired", "Session expired. Please sign in again.") from exc
    except jwt.PyJWTError as exc:
        raise ApiError(401, "invalid_token", "Invalid access token") from exc
    try:
        return uuid.UUID(payload["sub"])
    except (ValueError, TypeError) as exc:
        raise ApiError(401, "invalid_token", "Invalid access token") from exc
