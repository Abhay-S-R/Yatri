def test_list_public(client):
    r = client.get("/api/v1/destinations")
    assert r.status_code == 200
    ids = {d["id"] for d in r.json()}
    assert {"ziro", "dzukou", "spiti-kaza", "majuli"}.issubset(ids)
    assert len(ids) >= 10


def test_detail_includes_provenance(client):
    r = client.get("/api/v1/destinations/ziro")
    assert r.status_code == 200
    d = r.json()
    assert d["permit"]["status"] == "required"
    assert d["permit"]["official_url"].startswith("https://eilp.arunachal.gov.in")
    assert d["permit"]["verified_at"]
    assert d["permit"]["source_url"]
    assert d["emergency_number"] == "112"
    assert d["fact_sources"] and all(f["source"]["url"] for f in d["fact_sources"])
    assert d["review_status"] == "needs_review"


def test_unresearched_permit_is_never_not_required(client):
    for dest_id in ("majuli", "spiti-kaza", "gurez", "chitkul", "munsiyari"):
        d = client.get(f"/api/v1/destinations/{dest_id}").json()
        assert d["permit"]["status"] in ("unknown", "needs_confirmation")
        assert "not" not in d["permit"]["status"]
        assert (
            "verify" in d["permit"]["explanation"].lower()
            or "check" in d["permit"]["explanation"].lower()
        )


def test_added_permit_required_destinations(client):
    for dest_id in ("tawang", "mechuka", "champhai", "ukhrul", "agatti"):
        d = client.get(f"/api/v1/destinations/{dest_id}").json()
        assert d["permit"]["status"] == "required"
        assert d["permit"]["official_url"].startswith("https://")


def test_unknown_destination(client):
    r = client.get("/api/v1/destinations/atlantis")
    assert r.status_code == 404
    assert r.json() == {"error": {"code": "not_found", "message": "Destination not found"}}


def test_culture_cards_hidden_when_unreviewed_disabled(client, app):
    from app.config import Settings, get_settings

    app.dependency_overrides[get_settings] = lambda: Settings(
        env="test", show_unreviewed_content=False
    )
    d = client.get("/api/v1/destinations/ziro").json()
    assert d["culture_cards"] == []


def test_culture_cards_carry_review_status_and_source(client):
    d = client.get("/api/v1/destinations/majuli").json()
    assert d["culture_cards"]
    for c in d["culture_cards"]:
        assert c["review_status"] in ("approved", "needs_review", "needs_confirmation")
        assert c["source"]["url"]


def test_missing_optional_fields(client, db):
    from app.db.models import Destination

    dest = db.get(Destination, "majuli")
    dest.altitude_m = None
    dest.how_to_reach = None
    dest.best_months = None
    db.commit()
    r = client.get("/api/v1/destinations/majuli")
    assert r.status_code == 200
    assert r.json()["altitude_m"] is None


def test_hidden_destination_not_listed(client, db):
    from app.db.models import Destination

    db.get(Destination, "majuli").status = "hidden"
    db.commit()
    assert "majuli" not in {d["id"] for d in client.get("/api/v1/destinations").json()}
    assert client.get("/api/v1/destinations/majuli").status_code == 404


def test_health(client):
    assert client.get("/api/v1/health").json()["status"] == "ok"
