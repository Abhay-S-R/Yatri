from datetime import date

from app.services.packing_rules import TripFacts, build_packing_list, build_permit_items
from app.services.permits import PermitDecision


def facts(**kw):
    base = dict(
        start_date=date(2027, 4, 10),
        end_date=date(2027, 4, 12),
        interests=(),
        altitude_m=500,
        monsoon_months=(7, 8),
        winter_months=(12, 1),
        network_quality="good",
    )
    base.update(kw)
    return TripFacts(**base)


def labels(items):
    return {i.label for i in items}


def test_always_items_and_reasons():
    items = build_packing_list(facts())
    assert "Basic first-aid kit" in labels(items)
    assert "Emergency number 112 saved" in labels(items)
    assert all(i.reason for i in items)


def test_high_altitude():
    ls = labels(build_packing_list(facts(altitude_m=3800)))
    assert "Warm layers: fleece + insulated jacket" in ls
    assert any("doctor" in x for x in ls)


def test_low_altitude_no_altitude_gear():
    ls = labels(build_packing_list(facts(altitude_m=100)))
    assert not any("altitude" in x.lower() for x in ls)
    assert "Warm layers: fleece + insulated jacket" not in ls


def test_unknown_altitude_adds_uncertainty_not_silence():
    items = build_packing_list(facts(altitude_m=None))
    assert any("not verified" in i.label for i in items)
    assert "Warm layers: fleece + insulated jacket" not in labels(items)


def test_monsoon_overlap():
    ls = labels(build_packing_list(facts(start_date=date(2027, 7, 30), end_date=date(2027, 8, 2))))
    assert "Rain jacket or poncho" in ls


def test_monsoon_trekking_leeches():
    ls = labels(
        build_packing_list(
            facts(start_date=date(2027, 7, 1), end_date=date(2027, 7, 2), interests=("trekking",))
        )
    )
    assert "Leech socks / salt for trails" in ls


def test_unknown_season_is_flagged():
    ls = labels(build_packing_list(facts(monsoon_months=None, winter_months=None)))
    assert "Compact rain layer (season not verified)" in ls
    assert "Check night temperatures before packing" in ls


def test_winter():
    ls = labels(build_packing_list(facts(start_date=date(2027, 12, 30), end_date=date(2028, 1, 2))))
    assert "Thermal innerwear, gloves and woollen cap" in ls


def test_trekking_and_religious_sites():
    ls = labels(build_packing_list(facts(interests=("trekking", "religious_sites"))))
    assert "Headlamp + spare batteries" in ls
    assert "Modest clothing covering shoulders and knees" in ls


def test_weak_and_unknown_connectivity():
    assert "Download offline maps before you leave" in labels(
        build_packing_list(facts(network_quality="none"))
    )
    assert "Download offline maps before you leave" in labels(
        build_packing_list(facts(network_quality="unknown"))
    )
    assert "Download offline maps before you leave" not in labels(
        build_packing_list(facts(network_quality="good"))
    )


def test_trip_length():
    short = labels(build_packing_list(facts()))
    long = labels(build_packing_list(facts(end_date=date(2027, 4, 15))))
    assert "Extra change of clothes + small laundry kit" not in short
    assert "Extra change of clothes + small laundry kit" in long


def test_permit_items_required():
    d = PermitDecision(
        status="required",
        explanation="x",
        traveller_category="domestic_indian",
        permit_name="ILP",
        official_url="https://gov",
        documents="ID + photo",
    )
    items = build_permit_items(d)
    assert any(i.kind == "permit" and "Apply for ILP" in i.label for i in items)
    assert any(i.kind == "document" and i.label == "ID + photo" for i in items)
    assert all(i.source_kind == "curated" for i in items)


def test_permit_items_unknown_never_says_not_required():
    d = PermitDecision(status="unknown", explanation="x", traveller_category="domestic_indian")
    items = build_permit_items(d)
    assert any("Confirm permit requirement" in i.label for i in items)
    assert not any("not required" in i.label.lower() for i in items)
