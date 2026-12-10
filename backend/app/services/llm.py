"""Single server-side LLM adapter. Only FastAPI calls the model; keys never reach the app."""

import json
from typing import Protocol

import httpx

from app.config import Settings


class LLMUnavailable(Exception):
    """Timeout, rate limit, outage or other provider-side failure."""


class LLMProvider(Protocol):
    name: str

    def generate(self, prompt: str, context: dict) -> str: ...


class GeminiProvider:
    def __init__(self, settings: Settings):
        self.name = f"gemini:{settings.gemini_model}"
        self._settings = settings

    def generate(self, prompt: str, context: dict) -> str:
        s = self._settings
        url = (
            "https://generativelanguage.googleapis.com/v1beta/models/"
            f"{s.gemini_model}:generateContent"
        )
        body = {
            "contents": [{"role": "user", "parts": [{"text": prompt}]}],
            "generationConfig": {"responseMimeType": "application/json", "temperature": 0.6},
        }
        try:
            resp = httpx.post(
                url,
                json=body,
                headers={"x-goog-api-key": s.gemini_api_key or ""},
                timeout=s.llm_timeout_seconds,
            )
        except httpx.HTTPError as exc:
            raise LLMUnavailable(f"provider request failed: {type(exc).__name__}") from exc
        if resp.status_code != 200:
            raise LLMUnavailable(f"provider returned HTTP {resp.status_code}")
        try:
            parts = resp.json()["candidates"][0]["content"]["parts"]
            return "".join(p.get("text", "") for p in parts)
        except (KeyError, IndexError, ValueError) as exc:
            raise LLMUnavailable("provider response had no content") from exc


class MockProvider:
    """Deterministic local planner used for development, tests and offline demos when no
    API key is configured. Produces the same JSON contract as the real model."""

    name = "mock"

    _IDEAS = {
        "nature": ("Viewpoint walk", "Easy walk to a local viewpoint; go early for clear views."),
        "trekking": ("Day hike", "Hike a marked trail with a local guide if available."),
        "culture": ("Village visit", "Walk through a nearby village; ask before photographing."),
        "religious_sites": ("Visit a local shrine", "Dress modestly and follow posted rules."),
        "photography": ("Golden-hour photo walk", "Scout a spot for sunrise or sunset light."),
        "food": ("Try local food", "Look for a homestay meal or small local eatery."),
        "adventure": ("Outdoor activity", "Ask locally for a licensed operator."),
    }

    def generate(self, prompt: str, context: dict) -> str:
        n = context["num_days"]
        interests = context["interests"] or ["nature", "culture"]
        base = context["destination_name"]
        per_day = {"relaxed": 2, "moderate": 3, "packed": 4}[context["pace"]]
        slots = ["morning", "afternoon", "evening", "night"]
        days = []
        for i in range(n):
            acts = []
            if i == 0:
                acts.append(
                    {
                        "time_of_day": "morning",
                        "title": f"Arrive in {base}",
                        "description": "Travel in, check in and rest. Keep the first day light.",
                        "est_duration_hours": 4,
                        "est_cost_inr": 1500,
                    }
                )
            while len(acts) < per_day:
                key = interests[(i + len(acts)) % len(interests)]
                title, desc = self._IDEAS[key]
                acts.append(
                    {
                        "time_of_day": slots[len(acts)],
                        "title": title,
                        "description": desc,
                        "est_duration_hours": 2.5,
                        "est_cost_inr": 500,
                    }
                )
            if i == n - 1 and n > 1:
                acts[-1] = {
                    "time_of_day": slots[len(acts) - 1],
                    "title": "Pack up and depart",
                    "description": "Leave buffer time for road or ferry delays.",
                    "est_duration_hours": 3,
                    "est_cost_inr": 1500,
                }
            days.append(
                {
                    "day_no": i + 1,
                    "base": base,
                    "travel_note": "Travel times are estimates; roads can be slow.",
                    "activities": acts,
                }
            )
        people = {"solo": 1, "couple": 2}.get(context["group_type"], 3)
        est = min(context["budget_inr"], 3000 * n * people)
        return json.dumps(
            {
                "summary": f"A {n}-day {context['pace']} trip to {base} focused on "
                + ", ".join(i.replace("_", " ") for i in interests)
                + ".",
                "estimated_budget_inr": est,
                "days": days,
                "warnings": ["Costs and travel times are rough estimates."],
            }
        )


def get_provider(settings: Settings) -> LLMProvider:
    if settings.llm_provider == "gemini":
        return GeminiProvider(settings)
    return MockProvider()
