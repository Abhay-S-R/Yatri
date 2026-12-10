import uuid
from datetime import UTC, datetime, timedelta

import jwt
import pytest

from app.config import get_settings
from app.errors import ApiError
from app.services import auth as auth_service
from tests.conftest import register_and_login

REG = "/api/v1/auth/register"
LOGIN = "/api/v1/auth/login"


def test_register_and_login(client):
    r = client.post(REG, json={"email": "  Traveller@Example.com ", "password": "longpassword"})
    assert r.status_code == 201
    assert r.json()["email"] == "traveller@example.com"
    assert "password" not in r.text
    r = client.post(LOGIN, json={"email": "traveller@example.com", "password": "longpassword"})
    assert r.status_code == 200
    body = r.json()
    assert body["token_type"] == "bearer" and body["access_token"]


def test_duplicate_email_case_insensitive(client):
    client.post(REG, json={"email": "x@example.com", "password": "longpassword"})
    r = client.post(REG, json={"email": "X@EXAMPLE.com", "password": "longpassword"})
    assert r.status_code == 409
    assert r.json()["error"]["code"] == "email_taken"


def test_short_password_rejected(client):
    r = client.post(REG, json={"email": "x@example.com", "password": "short"})
    assert r.status_code == 400
    assert r.json()["error"]["code"] == "invalid_input"


def test_wrong_password_and_unknown_email_same_error(client):
    client.post(REG, json={"email": "x@example.com", "password": "longpassword"})
    r1 = client.post(LOGIN, json={"email": "x@example.com", "password": "wrongpassword"})
    r2 = client.post(LOGIN, json={"email": "nobody@example.com", "password": "wrongpassword"})
    assert r1.status_code == r2.status_code == 401
    assert r1.json() == r2.json()


def test_password_is_hashed_with_argon2id(client, db):
    from app.db.repositories.users import get_by_email

    client.post(REG, json={"email": "x@example.com", "password": "longpassword"})
    user = get_by_email(db, "x@example.com")
    assert user.password_hash.startswith("$argon2id$")
    assert "longpassword" not in user.password_hash


def test_missing_token(client):
    r = client.get("/api/v1/trips")
    assert r.status_code == 401
    assert r.json()["error"]["code"] == "unauthorized"


def test_malformed_token(client):
    r = client.get("/api/v1/trips", headers={"Authorization": "Bearer not.a.jwt"})
    assert r.status_code == 401
    assert r.json()["error"]["code"] == "invalid_token"


def test_expired_token(client, db):
    headers = register_and_login(client)
    settings = get_settings()
    token = headers["Authorization"].split()[1]
    sub = jwt.decode(token, options={"verify_signature": False})["sub"]
    old = datetime.now(UTC) - timedelta(hours=5)
    expired = auth_service.issue_token(settings, uuid.UUID(sub), now=old)
    r = client.get("/api/v1/trips", headers={"Authorization": f"Bearer {expired}"})
    assert r.status_code == 401
    assert r.json()["error"]["code"] == "token_expired"


def test_wrong_signature_and_alg_none_rejected(client):
    headers = register_and_login(client)
    sub = jwt.decode(headers["Authorization"].split()[1], options={"verify_signature": False})[
        "sub"
    ]
    exp = int((datetime.now(UTC) + timedelta(hours=1)).timestamp())
    payload = {"sub": sub, "iss": "yatri-api", "exp": exp}
    forged = jwt.encode(payload, "some-other-secret-some-other-secret", algorithm="HS256")
    r = client.get("/api/v1/trips", headers={"Authorization": f"Bearer {forged}"})
    assert r.status_code == 401
    unsigned = jwt.encode(payload, None, algorithm="none")
    r = client.get("/api/v1/trips", headers={"Authorization": f"Bearer {unsigned}"})
    assert r.status_code == 401


def test_subject_parsing():
    settings = get_settings()
    uid = uuid.uuid4()
    assert auth_service.decode_subject(settings, auth_service.issue_token(settings, uid)) == uid
    bad = jwt.encode(
        {"sub": "not-a-uuid", "iss": settings.jwt_issuer, "exp": 9999999999},
        settings.jwt_secret,
        algorithm="HS256",
    )
    with pytest.raises(ApiError):
        auth_service.decode_subject(settings, bad)


def test_login_rate_limited(client):
    for _ in range(10):
        client.post(LOGIN, json={"email": "x@example.com", "password": "whatever1"})
    r = client.post(LOGIN, json={"email": "x@example.com", "password": "whatever1"})
    assert r.status_code == 429
    assert r.json()["error"]["code"] == "rate_limited"


def test_weak_secret_rejected_outside_local():
    from app.config import Settings

    with pytest.raises(ValueError):
        Settings(env="demo", jwt_secret="short")
