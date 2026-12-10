import os
from datetime import date, timedelta

os.environ["YATRI_ENV"] = "test"
os.environ["YATRI_DATABASE_URL"] = "sqlite://"
os.environ["YATRI_LLM_PROVIDER"] = "mock"
os.environ["YATRI_JWT_SECRET"] = "test-secret-test-secret-test-secret-123"

import pytest  # noqa: E402
from fastapi.testclient import TestClient  # noqa: E402

from app.config import get_settings  # noqa: E402
from app.db import connection  # noqa: E402
from app.db.models import Base  # noqa: E402
from app.db.seed import load_seed  # noqa: E402
from app.main import create_app  # noqa: E402
from app.routers.trips import provider_dep  # noqa: E402
from app.services.ratelimit import limiter  # noqa: E402


@pytest.fixture()
def engine():
    eng = connection.init_engine("sqlite://")
    Base.metadata.create_all(eng)
    db = next(connection.get_session())
    load_seed(db, get_settings().seed_dir)
    db.close()
    yield eng
    Base.metadata.drop_all(eng)


@pytest.fixture()
def db(engine):
    gen = connection.get_session()
    session = next(gen)
    yield session
    session.close()


@pytest.fixture()
def app(engine):
    limiter.reset()
    application = create_app()
    yield application
    application.dependency_overrides.clear()


@pytest.fixture()
def client(app):
    return TestClient(app)


def register_and_login(client, email="a@example.com", password="correct-horse-1"):
    r = client.post("/api/v1/auth/register", json={"email": email, "password": password})
    assert r.status_code == 201, r.text
    r = client.post("/api/v1/auth/login", json={"email": email, "password": password})
    assert r.status_code == 200, r.text
    return {"Authorization": f"Bearer {r.json()['access_token']}"}


@pytest.fixture()
def auth_a(client):
    return register_and_login(client, "a@example.com")


@pytest.fixture()
def auth_b(client):
    return register_and_login(client, "b@example.com")


def trip_body(**overrides):
    start = date.today() + timedelta(days=30)
    body = {
        "destination_id": "ziro",
        "start_date": start.isoformat(),
        "end_date": (start + timedelta(days=2)).isoformat(),
        "budget_inr": 25000,
        "group_type": "friends",
        "pace": "moderate",
        "interests": ["culture", "nature"],
    }
    body.update(overrides)
    return body


@pytest.fixture()
def trip(client, auth_a):
    r = client.post("/api/v1/trips/generate", json=trip_body(), headers=auth_a)
    assert r.status_code == 201, r.text
    return r.json()


class FakeProvider:
    name = "fake"

    def __init__(self, outputs):
        self.outputs = list(outputs)
        self.calls = 0

    def generate(self, prompt, context):
        self.calls += 1
        out = self.outputs.pop(0)
        if isinstance(out, Exception):
            raise out
        return out


@pytest.fixture()
def use_provider(app):
    def _set(provider):
        app.dependency_overrides[provider_dep] = lambda: provider
        return provider

    return _set
