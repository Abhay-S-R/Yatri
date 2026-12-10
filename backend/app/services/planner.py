"""Bounded itinerary generation: curated facts in, validated Itinerary out (or a clear error)."""

import json
import logging

from pydantic import ValidationError

from app.db.models import Destination
from app.errors import ApiError
from app.schemas.trips import Itinerary, TripGenerateIn
from app.services.llm import LLMProvider, LLMUnavailable

log = logging.getLogger(__name__)

MONTHS = "Jan Feb Mar Apr May Jun Jul Aug Sep Oct Nov Dec".split()


def _months(v: list[int] | None) -> str:
    return ", ".join(MONTHS[m - 1] for m in v) if v else "unknown"


def build_prompt(req: TripGenerateIn, dest: Destination) -> str:
    """Only destination facts and trip preferences — no user identity or documents."""
    facts = {
        "name": dest.name,
        "state": dest.state,
        "district": dest.district,
        "access_point": dest.access_point,
        "altitude_m_approx": dest.altitude_m,
        "overview": dest.overview,
        "how_to_reach": dest.how_to_reach,
        "best_months": _months(dest.best_months),
        "monsoon_months": _months(dest.monsoon_months),
        "road_access_note": dest.road_access_note,
    }
    prefs = {
        "start_date": req.start_date.isoformat(),
        "end_date": req.end_date.isoformat(),
        "num_days": req.num_days,
        "budget_inr_total": req.budget_inr,
        "group_type": req.group_type,
        "pace": req.pace,
        "interests": req.interests,
    }
    schema = {
        "summary": "string (max 1000 chars)",
        "estimated_budget_inr": "integer, total estimated trip cost in INR",
        "days": [
            {
                "day_no": "integer starting at 1, consecutive",
                "base": "string: where the traveller stays that night",
                "travel_note": "string or null",
                "activities": [
                    {
                        "time_of_day": "morning | afternoon | evening | night",
                        "title": "string (max 120 chars)",
                        "description": "string (max 600 chars)",
                        "est_duration_hours": "number or null",
                        "est_cost_inr": "integer or null",
                    }
                ],
            }
        ],
        "warnings": ["string"],
    }
    return (
        "You are Yatri's trip planner for responsible offbeat travel in India.\n"
        f"Plan exactly {req.num_days} day(s) at ONE destination using only the facts below.\n"
        "Rules:\n"
        "- Return ONLY JSON matching the schema. No markdown.\n"
        f"- 'days' must contain exactly {req.num_days} entries numbered 1..{req.num_days}.\n"
        "- 1 to 8 activities per day; fewer for a relaxed pace.\n"
        "- Costs and durations are rough estimates; never present them as verified.\n"
        "- Do NOT state permit requirements, fees, emergency numbers, hospital details, "
        "phone numbers, URLs or network coverage — Yatri adds those from verified data.\n"
        "- Do not invent named businesses. Prefer respectful, low-impact, locally rooted "
        "activities.\n"
        "- Put seasonal or road cautions in 'warnings' only if supported by the facts.\n\n"
        f"DESTINATION FACTS:\n{json.dumps(facts, ensure_ascii=False)}\n\n"
        f"TRAVELLER PREFERENCES:\n{json.dumps(prefs)}\n\n"
        f"JSON SCHEMA:\n{json.dumps(schema)}\n"
    )


def _parse(raw: str, expected_days: int) -> Itinerary:
    text = raw.strip()
    if text.startswith("```"):
        text = text.strip("`")
        text = text[text.find("{") :]
    data = json.loads(text)
    itinerary = Itinerary.model_validate(data)
    if len(itinerary.days) != expected_days:
        raise ValueError(f"expected {expected_days} days, got {len(itinerary.days)}")
    return itinerary


def generate_itinerary(provider: LLMProvider, req: TripGenerateIn, dest: Destination) -> Itinerary:
    prompt = build_prompt(req, dest)
    context = {
        "num_days": req.num_days,
        "interests": req.interests,
        "pace": req.pace,
        "group_type": req.group_type,
        "budget_inr": req.budget_inr,
        "start_date": req.start_date,
        "destination_name": dest.name,
    }
    last_error = ""
    for attempt in range(2):  # one validation retry
        attempt_prompt = prompt
        if attempt == 1:
            attempt_prompt += (
                "\nYour previous answer was invalid (" + last_error[:300] + "). "
                "Return corrected JSON only."
            )
        try:
            raw = provider.generate(attempt_prompt, context)
        except LLMUnavailable as exc:
            log.warning("LLM unavailable: %s", exc)
            raise ApiError(
                503, "ai_unavailable", "The trip planner is unavailable right now. Please retry."
            ) from exc
        try:
            return _parse(raw, req.num_days)
        except (ValueError, ValidationError) as exc:  # JSONDecodeError is a ValueError
            last_error = str(exc).splitlines()[0]
            log.warning("Invalid itinerary output (attempt %d): %s", attempt + 1, last_error)
    raise ApiError(
        502,
        "ai_invalid_output",
        "The planner returned an invalid itinerary. Nothing was saved — please retry.",
    )
