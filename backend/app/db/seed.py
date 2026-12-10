"""Transactional seed import. Fails loudly on duplicates, missing sources, or bad statuses.
Re-running replaces reference data (destinations, permits, sources, culture) without touching
user trips, so the same snapshot can be loaded repeatedly without duplicates."""

import csv
from datetime import date
from pathlib import Path

from sqlalchemy import delete, select
from sqlalchemy.orm import Session

from app.db import models as m


class SeedError(Exception):
    pass


def _rows(seed_dir: Path, name: str) -> list[dict[str, str]]:
    path = seed_dir / name
    if not path.exists():
        raise SeedError(f"Missing seed file: {path}")
    with path.open(newline="", encoding="utf-8") as f:
        return [{k: (v or "").strip() for k, v in row.items()} for row in csv.DictReader(f)]


def _opt(v: str) -> str | None:
    return v or None


def _date(v: str) -> date | None:
    return date.fromisoformat(v) if v else None


def _months(v: str) -> list[int] | None:
    if not v:
        return None
    months = [int(x) for x in v.split("|")]
    if any(not 1 <= x <= 12 for x in months):
        raise SeedError(f"Invalid month list: {v}")
    return months


def _require(value: str, allowed: tuple[str, ...], where: str) -> str:
    if value not in allowed:
        raise SeedError(f"{where}: '{value}' is not one of {allowed}")
    return value


def _unique(rows: list[dict], key: str, file: str) -> None:
    seen: set[str] = set()
    for r in rows:
        if r[key] in seen:
            raise SeedError(f"Duplicate {key} '{r[key]}' in {file}")
        seen.add(r[key])


def load_seed(db: Session, seed_dir: Path) -> dict[str, int]:
    sources = _rows(seed_dir, "sources.csv")
    dests = _rows(seed_dir, "destinations.csv")
    facts = _rows(seed_dir, "destination_fact_sources.csv")
    permits = _rows(seed_dir, "permit_rules.csv")
    cards = _rows(seed_dir, "culture_cards.csv")
    for rows, file in (
        (sources, "sources"),
        (dests, "destinations"),
        (permits, "permit_rules"),
        (cards, "culture_cards"),
    ):
        _unique(rows, "id", file)

    source_ids = {s["id"] for s in sources}
    dest_ids = {d["id"] for d in dests}

    def check_refs(row: dict, file: str) -> None:
        if row.get("source_id") and row["source_id"] not in source_ids:
            raise SeedError(f"{file} {row.get('id', '')}: unknown source '{row['source_id']}'")
        if "destination_id" in row and row["destination_id"] not in dest_ids:
            raise SeedError(f"{file}: unknown destination '{row['destination_id']}'")

    try:
        trip_dest_ids = set(db.scalars(select(m.Trip.destination_id).distinct()))
        missing = trip_dest_ids - dest_ids
        if missing:
            raise SeedError(f"Seed would remove destinations used by saved trips: {missing}")

        for model in (m.CultureCard, m.PermitRule, m.DestinationFactSource):
            db.execute(delete(model))
        db.execute(delete(m.Destination).where(m.Destination.id.not_in(dest_ids)))
        db.execute(delete(m.Source))
        db.flush()

        for s in sources:
            db.add(
                m.Source(
                    id=s["id"],
                    publisher=s["publisher"],
                    title=s["title"],
                    url=s["url"],
                    source_type=s["source_type"],
                    retrieved_at=_date(s["retrieved_at"]),
                    license_note=_opt(s["license_note"]),
                    permission_note=_opt(s["permission_note"]),
                )
            )
        db.flush()

        for d in dests:
            values = dict(
                name=d["name"],
                state=d["state"],
                district=_opt(d["district"]),
                access_point=_opt(d["access_point"]),
                latitude=float(d["latitude"]) if d["latitude"] else None,
                longitude=float(d["longitude"]) if d["longitude"] else None,
                altitude_m=int(d["altitude_m"]) if d["altitude_m"] else None,
                altitude_note=_opt(d["altitude_note"]),
                overview=d["overview"],
                how_to_reach=_opt(d["how_to_reach"]),
                best_months=_months(d["best_months"]),
                monsoon_months=_months(d["monsoon_months"]),
                winter_months=_months(d["winter_months"]),
                road_access_note=_opt(d["road_access_note"]),
                network_quality=_require(
                    d["network_quality"] or "unknown",
                    ("good", "limited", "none", "unknown"),
                    f"destination {d['id']} network_quality",
                ),
                network_note=_opt(d["network_note"]),
                nearest_atm_note=_opt(d["nearest_atm_note"]),
                nearest_fuel_note=_opt(d["nearest_fuel_note"]),
                nearest_hospital_note=_opt(d["nearest_hospital_note"]),
                emergency_number=d["emergency_number"] or "112",
                status=_require(d["status"], ("active", "hidden"), f"destination {d['id']}"),
                review_status=_require(
                    d["review_status"], m.REVIEW_STATUSES, f"destination {d['id']}"
                ),
                seed_version=d["seed_version"],
            )
            existing = db.get(m.Destination, d["id"])
            if existing:
                for k, v in values.items():
                    setattr(existing, k, v)
            else:
                db.add(m.Destination(id=d["id"], **values))
        db.flush()

        for f in facts:
            check_refs(f, "destination_fact_sources")
            db.add(
                m.DestinationFactSource(
                    destination_id=f["destination_id"],
                    field_key=f["field_key"],
                    source_id=f["source_id"],
                    verified_at=_date(f["verified_at"]),
                    review_status=_require(f["review_status"], m.REVIEW_STATUSES, "fact"),
                    verified_by=_opt(f["verified_by"]),
                    notes=_opt(f["notes"]),
                )
            )

        for p in permits:
            check_refs(p, "permit_rules")
            if not p["requirement_status"]:
                raise SeedError(f"permit {p['id']}: requirement_status must be explicit")
            db.add(
                m.PermitRule(
                    id=p["id"],
                    destination_id=p["destination_id"],
                    area=_opt(p["area"]),
                    traveller_category=p["traveller_category"],
                    requirement_status=_require(
                        p["requirement_status"], m.REQUIREMENT_STATUSES, f"permit {p['id']}"
                    ),
                    permit_name=_opt(p["permit_name"]),
                    issuing_authority=_opt(p["issuing_authority"]),
                    documents_summary=_opt(p["documents_summary"]),
                    steps_summary=_opt(p["steps_summary"]),
                    fee_note=_opt(p["fee_note"]),
                    official_url=_opt(p["official_url"]),
                    effective_from=_date(p["effective_from"]),
                    effective_to=_date(p["effective_to"]),
                    verified_at=_date(p["verified_at"]),
                    review_status=_require(
                        p["review_status"], m.REVIEW_STATUSES, f"permit {p['id']}"
                    ),
                    source_id=p["source_id"],
                    notes=_opt(p["notes"]),
                )
            )

        for c in cards:
            check_refs(c, "culture_cards")
            db.add(
                m.CultureCard(
                    id=c["id"],
                    destination_id=c["destination_id"],
                    kind=c["kind"],
                    title=c["title"],
                    body=c["body"],
                    source_id=c["source_id"],
                    review_status=_require(c["review_status"], m.REVIEW_STATUSES, "culture"),
                    reviewed_at=_date(c["reviewed_at"]),
                )
            )
        db.commit()
    except Exception:
        db.rollback()
        raise
    return {
        "sources": len(sources),
        "destinations": len(dests),
        "facts": len(facts),
        "permit_rules": len(permits),
        "culture_cards": len(cards),
    }
