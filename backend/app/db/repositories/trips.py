"""Ownership-scoped trip queries. Every private read/write filters by authenticated user_id
in SQL; absent and non-owned records are indistinguishable (both return None)."""

import uuid

from sqlalchemy import select
from sqlalchemy.orm import Session, selectinload

from app.db.models import ChecklistItem, Trip, TripDay


def list_for_user(db: Session, user_id: uuid.UUID) -> list[Trip]:
    return list(
        db.scalars(select(Trip).where(Trip.user_id == user_id).order_by(Trip.created_at.desc()))
    )


def get_owned(db: Session, trip_id: uuid.UUID, user_id: uuid.UUID) -> Trip | None:
    return db.scalar(
        select(Trip)
        .where(Trip.id == trip_id, Trip.user_id == user_id)
        .options(selectinload(Trip.days), selectinload(Trip.checklist))
    )


def get_owned_day(
    db: Session, trip_id: uuid.UUID, user_id: uuid.UUID, day_no: int
) -> TripDay | None:
    return db.scalar(
        select(TripDay)
        .join(Trip, Trip.id == TripDay.trip_id)
        .where(TripDay.trip_id == trip_id, TripDay.day_no == day_no, Trip.user_id == user_id)
    )


def get_owned_item(
    db: Session, trip_id: uuid.UUID, user_id: uuid.UUID, item_id: uuid.UUID
) -> ChecklistItem | None:
    return db.scalar(
        select(ChecklistItem)
        .join(Trip, Trip.id == ChecklistItem.trip_id)
        .where(
            ChecklistItem.id == item_id,
            ChecklistItem.trip_id == trip_id,
            Trip.user_id == user_id,
        )
    )


def owns_trip(db: Session, trip_id: uuid.UUID, user_id: uuid.UUID) -> bool:
    return db.scalar(select(Trip.id).where(Trip.id == trip_id, Trip.user_id == user_id)) is not None


def next_position(db: Session, trip_id: uuid.UUID) -> int:
    positions = db.scalars(
        select(ChecklistItem.position).where(ChecklistItem.trip_id == trip_id)
    ).all()
    return (max(positions) + 1) if positions else 0
