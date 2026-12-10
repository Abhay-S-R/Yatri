from dataclasses import asdict
from datetime import date

from sqlalchemy import select
from sqlalchemy.orm import Session

from app.config import Settings
from app.db.models import CultureCard, Destination, DestinationFactSource, Source
from app.errors import not_found
from app.schemas.destinations import (
    CultureCardOut,
    DestinationDetail,
    DestinationSummary,
    FactSourceOut,
    PermitDecisionOut,
    SourceOut,
)
from app.services.permits import PermitDecision, resolve_permit


def _source_out(s: Source | None) -> SourceOut | None:
    if s is None:
        return None
    return SourceOut(
        id=s.id,
        publisher=s.publisher,
        title=s.title,
        url=s.url,
        retrieved_at=s.retrieved_at,
        license_note=s.license_note,
    )


def permit_out(decision: PermitDecision) -> PermitDecisionOut:
    data = asdict(decision)
    data.pop("rule_ids", None)
    return PermitDecisionOut(**data)


def get_active(db: Session, destination_id: str) -> Destination:
    dest = db.get(Destination, destination_id)
    if dest is None or dest.status != "active":
        raise not_found("Destination")
    return dest


def _summary(dest: Destination, permit: PermitDecision) -> dict:
    return dict(
        id=dest.id,
        name=dest.name,
        state=dest.state,
        district=dest.district,
        altitude_m=dest.altitude_m,
        best_months=dest.best_months,
        overview=dest.overview,
        network_quality=dest.network_quality,
        permit_status=permit.status,
        review_status=dest.review_status,
    )


def list_destinations(db: Session, settings: Settings) -> list[DestinationSummary]:
    dests = db.scalars(
        select(Destination).where(Destination.status == "active").order_by(Destination.name)
    )
    today = date.today()
    out = []
    for d in dests:
        permit = resolve_permit(db, d.id, settings.supported_traveller_category, today)
        out.append(DestinationSummary(**_summary(d, permit)))
    return out


def get_detail(db: Session, settings: Settings, destination_id: str) -> DestinationDetail:
    dest = get_active(db, destination_id)
    permit = resolve_permit(db, dest.id, settings.supported_traveller_category, date.today())

    card_q = select(CultureCard).where(CultureCard.destination_id == dest.id)
    if not settings.show_unreviewed_content:
        card_q = card_q.where(CultureCard.review_status == "approved")
    cards = list(db.scalars(card_q.order_by(CultureCard.id)))
    facts = list(
        db.scalars(
            select(DestinationFactSource)
            .where(DestinationFactSource.destination_id == dest.id)
            .order_by(DestinationFactSource.id)
        )
    )
    source_ids = {c.source_id for c in cards} | {f.source_id for f in facts}
    sources = (
        {s.id: s for s in db.scalars(select(Source).where(Source.id.in_(source_ids)))}
        if source_ids
        else {}
    )

    return DestinationDetail(
        **_summary(dest, permit),
        access_point=dest.access_point,
        latitude=dest.latitude,
        longitude=dest.longitude,
        altitude_note=dest.altitude_note,
        how_to_reach=dest.how_to_reach,
        monsoon_months=dest.monsoon_months,
        winter_months=dest.winter_months,
        road_access_note=dest.road_access_note,
        network_note=dest.network_note,
        nearest_atm_note=dest.nearest_atm_note,
        nearest_fuel_note=dest.nearest_fuel_note,
        nearest_hospital_note=dest.nearest_hospital_note,
        emergency_number=dest.emergency_number,
        seed_version=dest.seed_version,
        permit=permit_out(permit),
        culture_cards=[
            CultureCardOut(
                id=c.id,
                kind=c.kind,
                title=c.title,
                body=c.body,
                review_status=c.review_status,
                source=_source_out(sources.get(c.source_id)),
            )
            for c in cards
        ],
        fact_sources=[
            FactSourceOut(
                field_key=f.field_key,
                review_status=f.review_status,
                verified_at=f.verified_at,
                source=_source_out(sources[f.source_id]),
            )
            for f in facts
            if f.source_id in sources
        ],
    )
