def test_toggle_idempotent_and_persisted(client, auth_a, trip):
    item = trip["checklist"][0]
    u = f"/api/v1/trips/{trip['id']}/checklist/{item['id']}"
    for _ in range(2):
        r = client.patch(u, json={"checked": True}, headers=auth_a)
        assert r.status_code == 200 and r.json()["checked"] is True
    t = client.get(f"/api/v1/trips/{trip['id']}", headers=auth_a).json()
    assert next(i for i in t["checklist"] if i["id"] == item["id"])["checked"] is True


def test_add_and_delete_user_item(client, auth_a, trip):
    base = f"/api/v1/trips/{trip['id']}/checklist"
    r = client.post(base, json={"label": "Binoculars"}, headers=auth_a)
    assert r.status_code == 201
    item = r.json()
    assert item["source_kind"] == "user" and item["kind"] == "packing"
    t = client.get(f"/api/v1/trips/{trip['id']}", headers=auth_a).json()
    assert t["checklist"][-1]["label"] == "Binoculars"
    assert client.delete(f"{base}/{item['id']}", headers=auth_a).status_code == 204


def test_cannot_delete_rule_items(client, auth_a, trip):
    rule_item = next(i for i in trip["checklist"] if i["source_kind"] != "user")
    r = client.delete(f"/api/v1/trips/{trip['id']}/checklist/{rule_item['id']}", headers=auth_a)
    assert r.status_code == 400


def test_sources_distinguishable(trip):
    kinds = {i["source_kind"] for i in trip["checklist"]}
    assert {"rule", "curated"} <= kinds


def test_bad_payload(client, auth_a, trip):
    item = trip["checklist"][0]
    r = client.patch(
        f"/api/v1/trips/{trip['id']}/checklist/{item['id']}",
        json={"checked": "maybe"},
        headers=auth_a,
    )
    assert r.status_code == 400


def test_post_with_patch_override_toggles(client, auth_a, trip):
    item = trip["checklist"][0]
    u = f"/api/v1/trips/{trip['id']}/checklist/{item['id']}"
    r = client.post(
        u, json={"checked": True}, headers={**auth_a, "X-HTTP-Method-Override": "PATCH"}
    )
    assert r.status_code == 200 and r.json()["checked"] is True


def test_override_cannot_turn_post_into_delete(client, auth_a, trip):
    item = next(i for i in trip["checklist"] if i["source_kind"] != "user")
    u = f"/api/v1/trips/{trip['id']}/checklist/{item['id']}"
    r = client.post(u, headers={**auth_a, "X-HTTP-Method-Override": "DELETE"})
    assert r.status_code == 405
