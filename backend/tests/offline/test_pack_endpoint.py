import uuid


def test_pack_payload(client, auth_a, trip):
    r = client.get(f"/api/v1/trips/{trip['id']}/offline-pack", headers=auth_a)
    assert r.status_code == 200
    p = r.json()
    assert p["pack_version"] == 1
    assert p["generated_at"]
    assert p["trip"]["id"] == trip["id"]
    assert p["trip"]["days"] and p["trip"]["checklist"]
    assert p["destination"]["emergency_number"] == "112"
    assert p["trip"]["permit"]["status"] == "required"


def test_pack_has_no_sensitive_user_fields(client, auth_a, trip):
    text = client.get(f"/api/v1/trips/{trip['id']}/offline-pack", headers=auth_a).text
    assert "a@example.com" not in text
    assert "password" not in text
    assert "user_id" not in text


def test_pack_missing_trip(client, auth_a):
    r = client.get(f"/api/v1/trips/{uuid.uuid4()}/offline-pack", headers=auth_a)
    assert r.status_code == 404


def test_pack_ownership(client, auth_b, trip):
    r = client.get(f"/api/v1/trips/{trip['id']}/offline-pack", headers=auth_b)
    assert r.status_code == 404


def test_end_to_end_flow(client):
    """register -> generate -> edit -> checklist -> offline pack"""
    from tests.conftest import register_and_login, trip_body

    h = register_and_login(client, "e2e@example.com")
    dests = client.get("/api/v1/destinations").json()
    t = client.post(
        "/api/v1/trips/generate",
        json=trip_body(destination_id=dests[0]["id"], interests=["trekking"]),
        headers=h,
    ).json()
    client.put(
        f"/api/v1/trips/{t['id']}/days/1",
        json={"activities": [{"time_of_day": "morning", "title": "Edited"}]},
        headers=h,
    )
    client.patch(
        f"/api/v1/trips/{t['id']}/checklist/{t['checklist'][0]['id']}",
        json={"checked": True},
        headers=h,
    )
    pack = client.get(f"/api/v1/trips/{t['id']}/offline-pack", headers=h).json()
    assert pack["trip"]["days"][0]["activities"][0]["title"] == "Edited"
    assert pack["trip"]["checklist"][0]["checked"] is True
