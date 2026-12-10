import uuid
from datetime import date, datetime
from typing import Literal

from pydantic import BaseModel, ConfigDict, Field, field_validator, model_validator

from app.schemas.checklist import ChecklistItemOut
from app.schemas.destinations import PermitDecisionOut

GroupType = Literal["solo", "couple", "family", "friends"]
Pace = Literal["relaxed", "moderate", "packed"]
Interest = Literal[
    "nature", "trekking", "culture", "religious_sites", "photography", "food", "adventure"
]
TimeOfDay = Literal["morning", "afternoon", "evening", "night"]

ESTIMATE_LABEL = "AI estimate — not verified"


class Activity(BaseModel):
    """One itinerary activity. Shared by AI output validation and user edits."""

    model_config = ConfigDict(extra="ignore", str_strip_whitespace=True)

    time_of_day: TimeOfDay
    title: str = Field(min_length=1, max_length=120)
    description: str = Field(default="", max_length=600)
    est_duration_hours: float | None = Field(default=None, ge=0, le=24)
    est_cost_inr: int | None = Field(default=None, ge=0, le=1_000_000)


class ItineraryDay(BaseModel):
    model_config = ConfigDict(extra="ignore", str_strip_whitespace=True)

    day_no: int = Field(ge=1, le=31)
    base: str = Field(min_length=1, max_length=120)
    travel_note: str | None = Field(default=None, max_length=400)
    activities: list[Activity] = Field(min_length=1, max_length=8)


class Itinerary(BaseModel):
    """The only shape accepted from the model. Permit/emergency facts are not part of it."""

    model_config = ConfigDict(extra="ignore", str_strip_whitespace=True)

    summary: str = Field(min_length=1, max_length=1000)
    estimated_budget_inr: int = Field(ge=0, le=10_000_000)
    days: list[ItineraryDay] = Field(min_length=1, max_length=31)
    warnings: list[str] = Field(default_factory=list, max_length=10)

    @field_validator("warnings")
    @classmethod
    def _trim_warnings(cls, v: list[str]) -> list[str]:
        return [w.strip()[:300] for w in v if w and w.strip()]

    @model_validator(mode="after")
    def _sequential_days(self) -> "Itinerary":
        if [d.day_no for d in self.days] != list(range(1, len(self.days) + 1)):
            raise ValueError("days must be numbered 1..N in order")
        return self


class TripGenerateIn(BaseModel):
    model_config = ConfigDict(extra="forbid")

    destination_id: str = Field(min_length=1, max_length=64)
    start_date: date
    end_date: date
    budget_inr: int = Field(ge=1000, le=10_000_000)
    group_type: GroupType
    pace: Pace
    interests: list[Interest] = Field(default_factory=list, max_length=7)
    traveller_category: str = "domestic_indian"

    @field_validator("interests")
    @classmethod
    def _dedupe(cls, v: list[str]) -> list[str]:
        return list(dict.fromkeys(v))

    @model_validator(mode="after")
    def _dates(self) -> "TripGenerateIn":
        if self.end_date < self.start_date:
            raise ValueError("end_date must be on or after start_date")
        return self

    @property
    def num_days(self) -> int:
        return (self.end_date - self.start_date).days + 1


class DayUpdateIn(BaseModel):
    model_config = ConfigDict(extra="forbid", str_strip_whitespace=True)

    base: str | None = Field(default=None, min_length=1, max_length=120)
    travel_note: str | None = Field(default=None, max_length=400)
    activities: list[Activity] = Field(max_length=10)


class TripDayOut(BaseModel):
    day_no: int
    date: date
    base: str | None
    travel_note: str | None
    activities: list[Activity]


class TripDestinationRef(BaseModel):
    id: str
    name: str
    state: str


class TripSummaryOut(BaseModel):
    id: uuid.UUID
    destination: TripDestinationRef
    start_date: date
    end_date: date
    summary: str
    created_at: datetime
    updated_at: datetime


class TripOut(TripSummaryOut):
    budget_inr: int
    group_type: str
    pace: str
    interests: list[str]
    traveller_category: str
    estimated_budget_inr: int | None
    estimate_label: str = ESTIMATE_LABEL
    warnings: list[str]
    generated_by: str
    permit: PermitDecisionOut
    days: list[TripDayOut]
    checklist: list[ChecklistItemOut]
