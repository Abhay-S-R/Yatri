from datetime import date

from pydantic import BaseModel


class SourceOut(BaseModel):
    id: str
    publisher: str
    title: str
    url: str
    retrieved_at: date
    license_note: str | None = None


class PermitDecisionOut(BaseModel):
    status: str
    explanation: str
    traveller_category: str
    permit_name: str | None = None
    issuing_authority: str | None = None
    documents: str | None = None
    steps: str | None = None
    fee_note: str | None = None
    official_url: str | None = None
    source_title: str | None = None
    source_url: str | None = None
    verified_at: date | None = None


class CultureCardOut(BaseModel):
    id: str
    kind: str
    title: str
    body: str
    review_status: str
    source: SourceOut | None = None


class FactSourceOut(BaseModel):
    field_key: str
    review_status: str
    verified_at: date | None = None
    source: SourceOut


class DestinationSummary(BaseModel):
    id: str
    name: str
    state: str
    district: str | None = None
    altitude_m: int | None = None
    best_months: list[int] | None = None
    overview: str
    network_quality: str
    permit_status: str
    review_status: str


class DestinationDetail(DestinationSummary):
    access_point: str | None = None
    latitude: float | None = None
    longitude: float | None = None
    altitude_note: str | None = None
    how_to_reach: str | None = None
    monsoon_months: list[int] | None = None
    winter_months: list[int] | None = None
    road_access_note: str | None = None
    network_note: str | None = None
    nearest_atm_note: str | None = None
    nearest_fuel_note: str | None = None
    nearest_hospital_note: str | None = None
    emergency_number: str
    seed_version: str
    permit: PermitDecisionOut
    culture_cards: list[CultureCardOut]
    fact_sources: list[FactSourceOut]
