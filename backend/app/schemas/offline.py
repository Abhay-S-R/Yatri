from datetime import datetime
from typing import Literal

from pydantic import BaseModel

from app.schemas.trips import TripOut

OFFLINE_PACK_VERSION = 1


class OfflineDestination(BaseModel):
    id: str
    name: str
    state: str
    district: str | None
    altitude_m: int | None
    how_to_reach: str | None
    road_access_note: str | None
    network_note: str | None
    nearest_hospital_note: str | None
    nearest_atm_note: str | None
    emergency_number: str
    seed_version: str


class OfflinePack(BaseModel):
    """Read-only snapshot. Contains no user email, user id or credentials."""

    pack_version: Literal[1] = OFFLINE_PACK_VERSION
    generated_at: datetime
    trip: TripOut
    destination: OfflineDestination
