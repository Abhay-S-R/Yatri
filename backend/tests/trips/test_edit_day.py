def url(trip, day=1):
    return f"/api/v1/trips/{trip['id']}/days/{day}"


def test_valid_edit(client, auth_a, trip):
    acts = [
        {"time_of_day": "morning", "title": "Visit Hong village", "est_cost_inr": 200},
        {"time_of_day": "evening", "title": "Dinner at homestay"},
    ]
    r = client.put(url(trip), json={"activities": acts, "base": "Hapoli"}, headers=auth_a)
    assert r.status_code == 200
    day = r.json()["days"][0]
    assert [a["title"] for a in day["activities"]] == ["Visit Hong village", "Dinner at homestay"]
    again = client.get(f"/api/v1/trips/{trip['id']}", headers=auth_a).json()
    assert again["days"][0]["activities"] == day["activities"]
    assert again["days"][1] == trip["days"][1]


def test_remove_all_activities_allowed(client, auth_a, trip):
    r = client.put(url(trip, 2), json={"activities": []}, headers=auth_a)
    assert r.status_code == 200 and r.json()["days"][1]["activities"] == []


def test_invalid_activity(client, auth_a, trip):
    for bad in (
        {"time_of_day": "whenever", "title": "x"},
        {"time_of_day": "morning", "title": ""},
        {"time_of_day": "morning", "title": "x", "est_cost_inr": -5},
    ):
        r = client.put(url(trip), json={"activities": [bad]}, headers=auth_a)
        assert r.status_code == 400, bad
    unchanged = client.get(f"/api/v1/trips/{trip['id']}", headers=auth_a).json()
    assert unchanged["days"] == trip["days"]


def test_absent_day(client, auth_a, trip):
    r = client.put(url(trip, 9), json={"activities": []}, headers=auth_a)
    assert r.status_code == 404


def test_other_users_trip(client, auth_b, trip):
    r = client.put(url(trip), json={"activities": []}, headers=auth_b)
    assert r.status_code == 404
