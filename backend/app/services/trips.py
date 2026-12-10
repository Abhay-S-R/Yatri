import uuid
from datetime import UTC, datetime, timedelta

from sqlalchemy.exc import SQLAlchemyError
from sqlalchemy.orm import Session

from app.config import Settings
from app.db.models import ChecklistItem, Destination, Trip, TripDay
from app.db.repositories import trips as repo
from app.errors import ApiError, not_found
from app.schemas.checklist import ChecklistCreateIn, ChecklistItemOut
from app.schemas.offline import OfflineDestination, OfflinePack
from app.schemas.trips import (
    Activity,
    DayUpdateIn,
    TripDayOut,
    TripDestinationRef,
    TripGenerateIn,
    TripOut,
    TripSummaryOut,
)
from app.services import destinations as dest_svc
from app.services.llm import LLMProvider
from app.services.packing_rules import TripFacts, build_packing_list, build_permit_items
from app.services.permits import resolve_permit
from app.services.planner import generate_itinerary


def _dest_ref(dest: Destination) -> TripDestinationRef:
    return TripDestinationRef(id=dest.id, name=dest.name, state=dest.state)


def _item_out(i: ChecklistItem) -> ChecklistItemOut:
    return ChecklistItemOut(
        id=i.id,
        kind=i.kind,
        category=i.category,
        label=i.label,
        reason=i.reason,
        checked=i.checked,
        source_kind=i.source_kind,
    )


def to_out(db: Session, trip: Trip) -> TripOut:
    dest = db.get(Destination, trip.destination_id)
    assert dest is not None
    permit = resolve_permit(db, dest.id, trip.traveller_category, trip.start_date)
    return TripOut(
        id=trip.id,
        destination=_dest_ref(dest),
        start_date=trip.start_date,
        end_date=trip.end_date,
        summary=trip.summary,
        created_at=trip.created_at,
        updated_at=trip.updated_at,
        budget_inr=trip.budget_inr,
        group_type=trip.group_type,
        pace=trip.pace,
        interests=list(trip.interests),
        traveller_category=trip.traveller_category,
        estimated_budget_inr=trip.estimated_budget_inr,
        warnings=list(trip.warnings),
        generated_by=trip.generated_by,
        permit=dest_svc.permit_out(permit),
        days=[
            TripDayOut(
                day_no=d.day_no,
                date=d.date,
                base=d.base,
                travel_note=d.travel_note,
                activities=[Activity.model_validate(a) for a in d.activities],
            )
            for d in trip.days
        ],
        checklist=[_item_out(i) for i in trip.checklist],
    )


def generate_trip(
    db: Session,
    settings: Settings,
    provider: LLMProvider,
    user_id: uuid.UUID,
    req: TripGenerateIn,
) -> TripOut:
    if req.traveller_category != settings.supported_traveller_category:
        raise ApiError(
            400,
            "unsupported_traveller",
            "Only domestic Indian travellers are supported in this version.",
        )
    if req.num_days > settings.max_trip_days:
        raise ApiError(400, "trip_too_long", f"Trips can be at most {settings.max_trip_days} days.")
    today = datetime.now(UTC).date()
    if req.start_date < today - timedelta(days=1):
        raise ApiError(400, "start_in_past", "Start date cannot be in the past.")
    dest = dest_svc.get_active(db, req.destination_id)

    itinerary = generate_itinerary(provider, req, dest)  # raises before anything is saved

    permit = resolve_permit(db, dest.id, req.traveller_category, req.start_date)
    facts = TripFacts(
        start_date=req.start_date,
        end_date=req.end_date,
        interests=tuple(req.interests),
        altitude_m=dest.altitude_m,
        monsoon_months=tuple(dest.monsoon_months) if dest.monsoon_months else None,
        winter_months=tuple(dest.winter_months) if dest.winter_months else None,
        network_quality=dest.network_quality,
    )
    rule_items = build_permit_items(permit) + build_packing_list(facts)

    trip = Trip(
        user_id=user_id,
        destination_id=dest.id,
        start_date=req.start_date,
        end_date=req.end_date,
        budget_inr=req.budget_inr,
        group_type=req.group_type,
        pace=req.pace,
        interests=list(req.interests),
        traveller_category=req.traveller_category,
        summary=itinerary.summary,
        estimated_budget_inr=itinerary.estimated_budget_inr,
        warnings=itinerary.warnings,
        generated_by=provider.name,
    )
    trip.days = [
        TripDay(
            day_no=d.day_no,
            date=req.start_date + timedelta(days=d.day_no - 1),
            base=d.base,
            travel_note=d.travel_note,
            activities=[a.model_dump() for a in d.activities],
        )
        for d in itinerary.days
    ]
    trip.checklist = [
        ChecklistItem(
            kind=r.kind,
            category=r.category,
            label=r.label,
            reason=r.reason,
            source_kind=r.source_kind,
            position=i,
        )
        for i, r in enumerate(rule_items)
    ]
    db.add(trip)
    try:
        db.commit()
    except SQLAlchemyError as exc:
        db.rollback()
        raise ApiError(500, "save_failed", "Could not save the trip. Please retry.") from exc
    return get_trip(db, user_id, trip.id)


def list_trips(db: Session, user_id: uuid.UUID) -> list[TripSummaryOut]:
    out = []
    for t in repo.list_for_user(db, user_id):
        dest = db.get(Destination, t.destination_id)
        assert dest is not None
        out.append(
            TripSummaryOut(
                id=t.id,
                destination=_dest_ref(dest),
                start_date=t.start_date,
                end_date=t.end_date,
                summary=t.summary,
                created_at=t.created_at,
                updated_at=t.updated_at,
            )
        )
    return out


def get_trip(db: Session, user_id: uuid.UUID, trip_id: uuid.UUID) -> TripOut:
    trip = repo.get_owned(db, trip_id, user_id)
    if trip is None:
        raise not_found("Trip")
    return to_out(db, trip)


def update_day(
    db: Session, user_id: uuid.UUID, trip_id: uuid.UUID, day_no: int, body: DayUpdateIn
) -> TripOut:
    day = repo.get_owned_day(db, trip_id, user_id, day_no)
    if day is None:
        raise not_found("Trip day")
    day.activities = [a.model_dump() for a in body.activities]
    if body.base is not None:
        day.base = body.base
    if "travel_note" in body.model_fields_set:
        day.travel_note = body.travel_note
    trip = db.get(Trip, trip_id)
    assert trip is not None
    trip.updated_at = datetime.now(UTC)
    db.commit()
    db.expire_all()
    return get_trip(db, user_id, trip_id)


def set_checked(
    db: Session, user_id: uuid.UUID, trip_id: uuid.UUID, item_id: uuid.UUID, checked: bool
) -> ChecklistItemOut:
    item = repo.get_owned_item(db, trip_id, user_id, item_id)
    if item is None:
        raise not_found("Checklist item")
    if item.checked != checked:
        item.checked = checked
        db.commit()
    return _item_out(item)


def add_user_item(
    db: Session, user_id: uuid.UUID, trip_id: uuid.UUID, body: ChecklistCreateIn
) -> ChecklistItemOut:
    if not repo.owns_trip(db, trip_id, user_id):
        raise not_found("Trip")
    item = ChecklistItem(
        trip_id=trip_id,
        kind="packing",
        category=body.category,
        label=body.label,
        reason="Added by you",
        source_kind="user",
        position=repo.next_position(db, trip_id),
    )
    db.add(item)
    db.commit()
    return _item_out(item)


def delete_user_item(
    db: Session, user_id: uuid.UUID, trip_id: uuid.UUID, item_id: uuid.UUID
) -> None:
    item = repo.get_owned_item(db, trip_id, user_id, item_id)
    if item is None:
        raise not_found("Checklist item")
    if item.source_kind != "user":
        raise ApiError(400, "not_user_item", "Only items you added can be removed.")
    db.delete(item)
    db.commit()


def offline_pack(db: Session, user_id: uuid.UUID, trip_id: uuid.UUID) -> OfflinePack:
    trip = get_trip(db, user_id, trip_id)
    dest = db.get(Destination, trip.destination.id)
    assert dest is not None
    return OfflinePack(
        generated_at=datetime.now(UTC),
        trip=trip,
        destination=OfflineDestination(
            id=dest.id,
            name=dest.name,
            state=dest.state,
            district=dest.district,
            altitude_m=dest.altitude_m,
            how_to_reach=dest.how_to_reach,
            road_access_note=dest.road_access_note,
            network_note=dest.network_note,
            nearest_hospital_note=dest.nearest_hospital_note,
            nearest_atm_note=dest.nearest_atm_note,
            emergency_number=dest.emergency_number,
            seed_version=dest.seed_version,
        ),
    )
