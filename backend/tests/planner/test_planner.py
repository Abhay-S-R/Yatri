import json
from datetime import date

import pytest
from pydantic import ValidationError

from app.db.models import Destination
from app.errors import ApiError
from app.schemas.trips import Itinerary, TripGenerateIn
from app.services.llm import LLMUnavailable
from app.services.planner import build_prompt, generate_itinerary
from tests.conftest import FakeProvider


def req(**kw):
    base = dict(
        destination_id="ziro",
        start_date=date(2027, 4, 1),
        end_date=date(2027, 4, 2),
        budget_inr=20000,
        group_type="solo",
        pace="relaxed",
        interests=["nature"],
    )
    base.update(kw)
    return TripGenerateIn(**base)


def valid(days=2):
    return {
        "summary": "Nice trip",
        "estimated_budget_inr": 10000,
        "days": [
            {
                "day_no": i,
                "base": "Hapoli",
                "activities": [{"time_of_day": "morning", "title": "Walk"}],
            }
            for i in range(1, days + 1)
        ],
        "warnings": [],
    }


@pytest.fixture()
def dest(db):
    return db.get(Destination, "ziro")


def test_valid_itinerary_schema():
    Itinerary.model_validate(valid())


@pytest.mark.parametrize(
    "mutate",
    [
        lambda d: d.pop("summary"),
        lambda d: d.update(days=[]),
        lambda d: d["days"][0].update(activities=[]),
        lambda d: d["days"][0]["activities"][0].update(time_of_day="midnight"),
        lambda d: d["days"][1].update(day_no=5),
        lambda d: d.update(estimated_budget_inr=-1),
        lambda d: d["days"][0]["activities"][0].update(title="x" * 500),
    ],
)
def test_invalid_itinerary_schema(mutate):
    d = valid()
    mutate(d)
    with pytest.raises(ValidationError):
        Itinerary.model_validate(d)


def test_prompt_is_bounded(dest):
    p = build_prompt(req(), dest)
    assert "Do NOT state permit" in p
    assert "estimates" in p
    assert dest.name in p
    assert "@" not in p  # no user email


def test_success_first_try(dest):
    prov = FakeProvider([json.dumps(valid())])
    it = generate_itinerary(prov, req(), dest)
    assert len(it.days) == 2 and prov.calls == 1


def test_markdown_fenced_json_accepted(dest):
    prov = FakeProvider(["```json\n" + json.dumps(valid()) + "\n```"])
    assert generate_itinerary(prov, req(), dest).summary == "Nice trip"


def test_retry_once_then_success(dest):
    prov = FakeProvider(["not json", json.dumps(valid())])
    generate_itinerary(prov, req(), dest)
    assert prov.calls == 2


def test_wrong_day_count_retried_then_fails(dest):
    prov = FakeProvider([json.dumps(valid(days=3)), json.dumps(valid(days=1))])
    with pytest.raises(ApiError) as e:
        generate_itinerary(prov, req(), dest)
    assert e.value.code == "ai_invalid_output" and prov.calls == 2


def test_provider_outage(dest):
    prov = FakeProvider([LLMUnavailable("timeout")])
    with pytest.raises(ApiError) as e:
        generate_itinerary(prov, req(), dest)
    assert e.value.status_code == 503 and e.value.code == "ai_unavailable"


def test_extra_fields_from_model_are_dropped(dest):
    d = valid()
    d["permit_required"] = False
    d["days"][0]["emergency_phone"] = "999"
    it = generate_itinerary(FakeProvider([json.dumps(d)]), req(), dest)
    dumped = it.model_dump()
    assert "permit_required" not in dumped
    assert "emergency_phone" not in dumped["days"][0]


def test_mock_provider_produces_valid_output(dest):
    from app.services.llm import MockProvider

    for pace in ("relaxed", "moderate", "packed"):
        for n in (1, 3, 7):
            r = req(pace=pace, end_date=date(2027, 4, n))
            it = generate_itinerary(MockProvider(), r, dest)
            assert len(it.days) == n
