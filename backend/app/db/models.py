"""Relational schema (architecture.md section 6). Portable across SQLite and Postgres."""

import uuid
from datetime import UTC, date, datetime

from sqlalchemy import (
    JSON,
    Boolean,
    CheckConstraint,
    Date,
    DateTime,
    Float,
    ForeignKey,
    Integer,
    String,
    Text,
    UniqueConstraint,
    Uuid,
)
from sqlalchemy.dialects.postgresql import JSONB
from sqlalchemy.orm import DeclarativeBase, Mapped, mapped_column, relationship

JsonType = JSON().with_variant(JSONB(), "postgresql")


def utcnow() -> datetime:
    return datetime.now(UTC)


class Base(DeclarativeBase):
    pass


REQUIREMENT_STATUSES = ("required", "conditional", "not_required", "unknown")
REVIEW_STATUSES = ("approved", "needs_review", "needs_confirmation")
CHECKLIST_KINDS = ("packing", "permit", "document")
CHECKLIST_SOURCE_KINDS = ("rule", "curated", "user")


def _in(col: str, values: tuple[str, ...]) -> str:
    return f"{col} IN ({', '.join(repr(v) for v in values)})"


class User(Base):
    __tablename__ = "users"
    id: Mapped[uuid.UUID] = mapped_column(Uuid, primary_key=True, default=uuid.uuid4)
    email_normalized: Mapped[str] = mapped_column(String(320), unique=True, nullable=False)
    password_hash: Mapped[str] = mapped_column(Text, nullable=False)
    created_at: Mapped[datetime] = mapped_column(DateTime(timezone=True), default=utcnow)


class Source(Base):
    __tablename__ = "sources"
    id: Mapped[str] = mapped_column(String(64), primary_key=True)
    publisher: Mapped[str] = mapped_column(Text, nullable=False)
    title: Mapped[str] = mapped_column(Text, nullable=False)
    url: Mapped[str] = mapped_column(Text, nullable=False)
    source_type: Mapped[str] = mapped_column(String(64), nullable=False)
    retrieved_at: Mapped[date] = mapped_column(Date, nullable=False)
    license_note: Mapped[str | None] = mapped_column(Text)
    permission_note: Mapped[str | None] = mapped_column(Text)


class Destination(Base):
    __tablename__ = "destinations"
    id: Mapped[str] = mapped_column(String(64), primary_key=True)
    name: Mapped[str] = mapped_column(Text, nullable=False)
    state: Mapped[str] = mapped_column(Text, nullable=False)
    district: Mapped[str | None] = mapped_column(Text)
    access_point: Mapped[str | None] = mapped_column(Text)
    latitude: Mapped[float | None] = mapped_column(Float)
    longitude: Mapped[float | None] = mapped_column(Float)
    altitude_m: Mapped[int | None] = mapped_column(Integer)
    altitude_note: Mapped[str | None] = mapped_column(Text)
    overview: Mapped[str] = mapped_column(Text, nullable=False)
    how_to_reach: Mapped[str | None] = mapped_column(Text)
    best_months: Mapped[list[int] | None] = mapped_column(JsonType)
    monsoon_months: Mapped[list[int] | None] = mapped_column(JsonType)
    winter_months: Mapped[list[int] | None] = mapped_column(JsonType)
    road_access_note: Mapped[str | None] = mapped_column(Text)
    network_quality: Mapped[str] = mapped_column(String(16), nullable=False, default="unknown")
    network_note: Mapped[str | None] = mapped_column(Text)
    nearest_atm_note: Mapped[str | None] = mapped_column(Text)
    nearest_fuel_note: Mapped[str | None] = mapped_column(Text)
    nearest_hospital_note: Mapped[str | None] = mapped_column(Text)
    emergency_number: Mapped[str] = mapped_column(String(16), nullable=False, default="112")
    status: Mapped[str] = mapped_column(String(16), nullable=False, default="active")
    review_status: Mapped[str] = mapped_column(String(32), nullable=False)
    seed_version: Mapped[str] = mapped_column(String(32), nullable=False)

    __table_args__ = (
        CheckConstraint(_in("network_quality", ("good", "limited", "none", "unknown"))),
        CheckConstraint(_in("review_status", REVIEW_STATUSES)),
        CheckConstraint(_in("status", ("active", "hidden"))),
    )


class DestinationFactSource(Base):
    __tablename__ = "destination_fact_sources"
    id: Mapped[int] = mapped_column(Integer, primary_key=True, autoincrement=True)
    destination_id: Mapped[str] = mapped_column(
        ForeignKey("destinations.id", ondelete="CASCADE"), index=True
    )
    field_key: Mapped[str] = mapped_column(String(64), nullable=False)
    source_id: Mapped[str] = mapped_column(ForeignKey("sources.id"), nullable=False)
    verified_at: Mapped[date | None] = mapped_column(Date)
    review_status: Mapped[str] = mapped_column(String(32), nullable=False)
    verified_by: Mapped[str | None] = mapped_column(Text)
    notes: Mapped[str | None] = mapped_column(Text)
    __table_args__ = (CheckConstraint(_in("review_status", REVIEW_STATUSES)),)


class PermitRule(Base):
    __tablename__ = "permit_rules"
    id: Mapped[str] = mapped_column(String(64), primary_key=True)
    destination_id: Mapped[str] = mapped_column(
        ForeignKey("destinations.id", ondelete="CASCADE"), index=True
    )
    area: Mapped[str | None] = mapped_column(Text)
    traveller_category: Mapped[str] = mapped_column(String(64), nullable=False)
    # No server default: NULL must never silently become "not_required".
    requirement_status: Mapped[str] = mapped_column(String(32), nullable=False)
    permit_name: Mapped[str | None] = mapped_column(Text)
    issuing_authority: Mapped[str | None] = mapped_column(Text)
    documents_summary: Mapped[str | None] = mapped_column(Text)
    steps_summary: Mapped[str | None] = mapped_column(Text)
    fee_note: Mapped[str | None] = mapped_column(Text)
    official_url: Mapped[str | None] = mapped_column(Text)
    effective_from: Mapped[date | None] = mapped_column(Date)
    effective_to: Mapped[date | None] = mapped_column(Date)
    verified_at: Mapped[date | None] = mapped_column(Date)
    review_status: Mapped[str] = mapped_column(String(32), nullable=False)
    source_id: Mapped[str] = mapped_column(ForeignKey("sources.id"), nullable=False)
    notes: Mapped[str | None] = mapped_column(Text)

    __table_args__ = (
        CheckConstraint(_in("requirement_status", REQUIREMENT_STATUSES)),
        CheckConstraint(_in("review_status", REVIEW_STATUSES)),
    )


class CultureCard(Base):
    __tablename__ = "culture_cards"
    id: Mapped[str] = mapped_column(String(64), primary_key=True)
    destination_id: Mapped[str] = mapped_column(
        ForeignKey("destinations.id", ondelete="CASCADE"), index=True
    )
    kind: Mapped[str] = mapped_column(String(32), nullable=False)
    title: Mapped[str] = mapped_column(Text, nullable=False)
    body: Mapped[str] = mapped_column(Text, nullable=False)
    source_id: Mapped[str] = mapped_column(ForeignKey("sources.id"), nullable=False)
    review_status: Mapped[str] = mapped_column(String(32), nullable=False)
    reviewed_at: Mapped[date | None] = mapped_column(Date)
    __table_args__ = (CheckConstraint(_in("review_status", REVIEW_STATUSES)),)


class Trip(Base):
    __tablename__ = "trips"
    id: Mapped[uuid.UUID] = mapped_column(Uuid, primary_key=True, default=uuid.uuid4)
    user_id: Mapped[uuid.UUID] = mapped_column(
        ForeignKey("users.id", ondelete="CASCADE"), index=True, nullable=False
    )
    destination_id: Mapped[str] = mapped_column(
        ForeignKey("destinations.id"), index=True, nullable=False
    )
    start_date: Mapped[date] = mapped_column(Date, nullable=False)
    end_date: Mapped[date] = mapped_column(Date, nullable=False)
    budget_inr: Mapped[int] = mapped_column(Integer, nullable=False)
    group_type: Mapped[str] = mapped_column(String(32), nullable=False)
    pace: Mapped[str] = mapped_column(String(32), nullable=False)
    interests: Mapped[list[str]] = mapped_column(JsonType, nullable=False, default=list)
    traveller_category: Mapped[str] = mapped_column(String(64), nullable=False)
    summary: Mapped[str] = mapped_column(Text, nullable=False)
    estimated_budget_inr: Mapped[int | None] = mapped_column(Integer)
    warnings: Mapped[list[str]] = mapped_column(JsonType, nullable=False, default=list)
    generated_by: Mapped[str] = mapped_column(String(64), nullable=False)
    created_at: Mapped[datetime] = mapped_column(DateTime(timezone=True), default=utcnow)
    updated_at: Mapped[datetime] = mapped_column(
        DateTime(timezone=True), default=utcnow, onupdate=utcnow
    )

    days: Mapped[list["TripDay"]] = relationship(
        back_populates="trip", cascade="all, delete-orphan", order_by="TripDay.day_no"
    )
    checklist: Mapped[list["ChecklistItem"]] = relationship(
        back_populates="trip", cascade="all, delete-orphan", order_by="ChecklistItem.position"
    )

    __table_args__ = (
        CheckConstraint("end_date >= start_date", name="ck_trip_dates"),
        CheckConstraint("budget_inr > 0", name="ck_trip_budget"),
    )


class TripDay(Base):
    __tablename__ = "trip_days"
    id: Mapped[int] = mapped_column(Integer, primary_key=True, autoincrement=True)
    trip_id: Mapped[uuid.UUID] = mapped_column(
        ForeignKey("trips.id", ondelete="CASCADE"), index=True, nullable=False
    )
    day_no: Mapped[int] = mapped_column(Integer, nullable=False)
    date: Mapped[date] = mapped_column(Date, nullable=False)
    base: Mapped[str | None] = mapped_column(Text)
    travel_note: Mapped[str | None] = mapped_column(Text)
    activities: Mapped[list[dict]] = mapped_column(JsonType, nullable=False, default=list)
    trip: Mapped[Trip] = relationship(back_populates="days")
    __table_args__ = (UniqueConstraint("trip_id", "day_no"),)


class ChecklistItem(Base):
    __tablename__ = "checklist_items"
    id: Mapped[uuid.UUID] = mapped_column(Uuid, primary_key=True, default=uuid.uuid4)
    trip_id: Mapped[uuid.UUID] = mapped_column(
        ForeignKey("trips.id", ondelete="CASCADE"), index=True, nullable=False
    )
    kind: Mapped[str] = mapped_column(String(16), nullable=False)
    category: Mapped[str] = mapped_column(String(64), nullable=False)
    label: Mapped[str] = mapped_column(Text, nullable=False)
    reason: Mapped[str | None] = mapped_column(Text)
    checked: Mapped[bool] = mapped_column(Boolean, nullable=False, default=False)
    source_kind: Mapped[str] = mapped_column(String(16), nullable=False)
    position: Mapped[int] = mapped_column(Integer, nullable=False, default=0)
    trip: Mapped[Trip] = relationship(back_populates="checklist")

    __table_args__ = (
        CheckConstraint(_in("kind", CHECKLIST_KINDS)),
        CheckConstraint(_in("source_kind", CHECKLIST_SOURCE_KINDS)),
    )
