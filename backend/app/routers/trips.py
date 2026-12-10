import uuid

from fastapi import APIRouter, Depends, Response
from sqlalchemy.orm import Session

from app.config import Settings, get_settings
from app.db.connection import get_session
from app.dependencies.auth import get_current_user_id
from app.schemas.checklist import ChecklistCreateIn, ChecklistItemOut, ChecklistPatchIn
from app.schemas.offline import OfflinePack
from app.schemas.trips import DayUpdateIn, TripGenerateIn, TripOut, TripSummaryOut
from app.services import trips as svc
from app.services.llm import LLMProvider, get_provider
from app.services.ratelimit import limiter

router = APIRouter(prefix="/trips", tags=["trips"])


def provider_dep(settings: Settings = Depends(get_settings)) -> LLMProvider:
    return get_provider(settings)


@router.post("/generate", response_model=TripOut, status_code=201)
def generate(
    body: TripGenerateIn,
    user_id: uuid.UUID = Depends(get_current_user_id),
    db: Session = Depends(get_session),
    settings: Settings = Depends(get_settings),
    provider: LLMProvider = Depends(provider_dep),
):
    limiter.check(f"generate:{user_id}", settings.generate_rate_limit_per_hour, 3600)
    return svc.generate_trip(db, settings, provider, user_id, body)


@router.get("", response_model=list[TripSummaryOut])
def list_trips(
    user_id: uuid.UUID = Depends(get_current_user_id), db: Session = Depends(get_session)
):
    return svc.list_trips(db, user_id)


@router.get("/{trip_id}", response_model=TripOut)
def get_trip(
    trip_id: uuid.UUID,
    user_id: uuid.UUID = Depends(get_current_user_id),
    db: Session = Depends(get_session),
):
    return svc.get_trip(db, user_id, trip_id)


@router.put("/{trip_id}/days/{day_no}", response_model=TripOut)
def update_day(
    trip_id: uuid.UUID,
    day_no: int,
    body: DayUpdateIn,
    user_id: uuid.UUID = Depends(get_current_user_id),
    db: Session = Depends(get_session),
):
    return svc.update_day(db, user_id, trip_id, day_no, body)


@router.patch("/{trip_id}/checklist/{item_id}", response_model=ChecklistItemOut)
def patch_item(
    trip_id: uuid.UUID,
    item_id: uuid.UUID,
    body: ChecklistPatchIn,
    user_id: uuid.UUID = Depends(get_current_user_id),
    db: Session = Depends(get_session),
):
    return svc.set_checked(db, user_id, trip_id, item_id, body.checked)


@router.post("/{trip_id}/checklist", response_model=ChecklistItemOut, status_code=201)
def add_item(
    trip_id: uuid.UUID,
    body: ChecklistCreateIn,
    user_id: uuid.UUID = Depends(get_current_user_id),
    db: Session = Depends(get_session),
):
    return svc.add_user_item(db, user_id, trip_id, body)


@router.delete("/{trip_id}/checklist/{item_id}", status_code=204)
def delete_item(
    trip_id: uuid.UUID,
    item_id: uuid.UUID,
    user_id: uuid.UUID = Depends(get_current_user_id),
    db: Session = Depends(get_session),
):
    svc.delete_user_item(db, user_id, trip_id, item_id)
    return Response(status_code=204)


@router.get("/{trip_id}/offline-pack", response_model=OfflinePack)
def offline_pack(
    trip_id: uuid.UUID,
    user_id: uuid.UUID = Depends(get_current_user_id),
    db: Session = Depends(get_session),
):
    return svc.offline_pack(db, user_id, trip_id)
