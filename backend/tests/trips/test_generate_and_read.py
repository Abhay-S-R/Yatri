import json

from app.services.llm import LLMUnavailable
from tests.conftest import FakeProvider, trip_body


def test_generate_and_read_round_trip(client, auth_a, trip):
    assert trip["destination"]["id"] == "ziro"
    assert len(trip["days"]) == 3
    assert trip["estimate_label"].startswith("AI estimate")
    assert trip["permit"]["status"] == "required"
    kinds = {i["kind"] for i in trip["checklist"]}
    assert kinds == {"packing", "permit", "document"}
    r = client.get(f"/api/v1/trips/{trip['id']}", headers=auth_a)
    assert r.status_code == 200
    assert r.json()["days"] == trip["days"]
    listed = client.get("/api/v1/trips", headers=auth_a).json()
    assert [t["id"] for t in listed] == [trip["id"]]


def test_empty_list(client, auth_a):
    assert client.get("/api/v1/trips", headers=auth_a).json() == []


def test_trip_too_long(client, auth_a):
    body = trip_body()
    from datetime import date, timedelta

    start = date.fromisoformat(body["start_date"])
    body["end_date"] = (start + timedelta(days=10)).isoformat()
    r = client.post("/api/v1/trips/generate", json=body, headers=auth_a)
    assert r.status_code == 400 and r.json()["error"]["code"] == "trip_too_long"


def test_end_before_start(client, auth_a):
    body = trip_body(end_date="2020-01-01")
    r = client.post("/api/v1/trips/generate", json=body, headers=auth_a)
    assert r.status_code == 400


def test_start_in_past(client, auth_a):
    r = client.post(
        "/api/v1/trips/generate",
        json=trip_body(start_date="2020-01-01", end_date="2020-01-02"),
        headers=auth_a,
    )
    assert r.status_code == 400 and r.json()["error"]["code"] == "start_in_past"


def test_unknown_destination(client, auth_a):
    r = client.post(
        "/api/v1/trips/generate", json=trip_body(destination_id="nowhere"), headers=auth_a
    )
    assert r.status_code == 404


def test_unsupported_traveller(client, auth_a):
    r = client.post(
        "/api/v1/trips/generate",
        json=trip_body(traveller_category="foreign_national"),
        headers=auth_a,
    )
    assert r.status_code == 400 and r.json()["error"]["code"] == "unsupported_traveller"


def test_invalid_ai_output_saves_nothing(client, auth_a, use_provider):
    use_provider(FakeProvider(["{}", json.dumps({"summary": "x"})]))
    r = client.post("/api/v1/trips/generate", json=trip_body(), headers=auth_a)
    assert r.status_code == 502 and r.json()["error"]["code"] == "ai_invalid_output"
    assert client.get("/api/v1/trips", headers=auth_a).json() == []


def test_ai_outage_keeps_existing_trips(client, auth_a, trip, use_provider):
    use_provider(FakeProvider([LLMUnavailable("down")]))
    r = client.post("/api/v1/trips/generate", json=trip_body(), headers=auth_a)
    assert r.status_code == 503
    assert len(client.get("/api/v1/trips", headers=auth_a).json()) == 1
    assert client.get(f"/api/v1/trips/{trip['id']}/offline-pack", headers=auth_a).status_code == 200


def test_unknown_permit_destination_gets_confirm_item(client, auth_a):
    r = client.post(
        "/api/v1/trips/generate", json=trip_body(destination_id="majuli"), headers=auth_a
    )
    t = r.json()
    assert t["permit"]["status"] == "unknown"
    assert any("Confirm permit requirement" in i["label"] for i in t["checklist"])


def test_generation_rate_limit(client, auth_a):
    for _ in range(10):
        assert (
            client.post("/api/v1/trips/generate", json=trip_body(), headers=auth_a).status_code
            == 201
        )
    r = client.post("/api/v1/trips/generate", json=trip_body(), headers=auth_a)
    assert r.status_code == 429


def test_database_failure_handled(client, auth_a, monkeypatch):
    from sqlalchemy.exc import OperationalError
    from sqlalchemy.orm import Session

    def boom(self):
        raise OperationalError("commit", {}, Exception("db down"))

    monkeypatch.setattr(Session, "commit", boom)
    r = client.post("/api/v1/trips/generate", json=trip_body(), headers=auth_a)
    assert r.status_code == 500 and r.json()["error"]["code"] == "save_failed"
