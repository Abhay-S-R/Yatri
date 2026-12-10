"""User B must not read, edit, list, or download user A's trip or checklist."""

from tests.conftest import trip_body


def test_other_user_cannot_access_trip(client, trip, auth_b):
    tid = trip["id"]
    item = trip["checklist"][0]["id"]
    not_found = [
        client.get(f"/api/v1/trips/{tid}", headers=auth_b),
        client.get(f"/api/v1/trips/{tid}/offline-pack", headers=auth_b),
        client.put(
            f"/api/v1/trips/{tid}/days/1",
            json={"activities": [{"time_of_day": "morning", "title": "Hijack"}]},
            headers=auth_b,
        ),
        client.patch(
            f"/api/v1/trips/{tid}/checklist/{item}", json={"checked": True}, headers=auth_b
        ),
        client.post(f"/api/v1/trips/{tid}/checklist", json={"label": "x"}, headers=auth_b),
        client.delete(f"/api/v1/trips/{tid}/checklist/{item}", headers=auth_b),
    ]
    for r in not_found:
        assert r.status_code == 404, r.text
        assert r.json()["error"]["code"] == "not_found"
    assert client.get("/api/v1/trips", headers=auth_b).json() == []


def test_non_owned_and_absent_look_identical(client, trip, auth_b):
    import uuid

    r1 = client.get(f"/api/v1/trips/{trip['id']}", headers=auth_b)
    r2 = client.get(f"/api/v1/trips/{uuid.uuid4()}", headers=auth_b)
    assert r1.status_code == r2.status_code == 404
    assert r1.json() == r2.json()


def test_owner_unchanged_after_attack(client, trip, auth_a, auth_b):
    client.put(
        f"/api/v1/trips/{trip['id']}/days/1",
        json={"activities": [{"time_of_day": "morning", "title": "Hijack"}]},
        headers=auth_b,
    )
    r = client.get(f"/api/v1/trips/{trip['id']}", headers=auth_a)
    titles = [a["title"] for a in r.json()["days"][0]["activities"]]
    assert "Hijack" not in titles


def test_client_supplied_user_id_rejected(client, auth_a):
    body = trip_body(user_id="00000000-0000-0000-0000-000000000000")
    r = client.post("/api/v1/trips/generate", json=body, headers=auth_a)
    assert r.status_code == 400


def test_checklist_item_from_other_trip_not_reachable(client, auth_a, auth_b):
    ta = client.post("/api/v1/trips/generate", json=trip_body(), headers=auth_a).json()
    tb = client.post("/api/v1/trips/generate", json=trip_body(), headers=auth_b).json()
    # B uses own trip id with A's item id
    r = client.patch(
        f"/api/v1/trips/{tb['id']}/checklist/{ta['checklist'][0]['id']}",
        json={"checked": True},
        headers=auth_b,
    )
    assert r.status_code == 404
