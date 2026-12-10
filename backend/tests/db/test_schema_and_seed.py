import shutil
from datetime import date

import pytest
from sqlalchemy import func, select
from sqlalchemy.exc import IntegrityError

from app.config import get_settings
from app.db.models import Destination, PermitRule, Trip, User
from app.db.seed import SeedError, load_seed


def test_seed_is_idempotent(db):
    first = load_seed(db, get_settings().seed_dir)
    second = load_seed(db, get_settings().seed_dir)
    assert first == second
    assert db.scalar(select(func.count()).select_from(Destination)) == first["destinations"]
    assert db.scalar(select(func.count()).select_from(PermitRule)) == first["permit_rules"]


def test_seed_has_at_least_10_destinations(db):
    n = db.scalar(select(func.count()).select_from(Destination))
    assert n >= 10


def _copy_seed(tmp_path):
    dst = tmp_path / "seed"
    shutil.copytree(get_settings().seed_dir, dst)
    return dst


def test_seed_fails_on_missing_source(db, tmp_path):
    before = db.scalar(select(func.count()).select_from(PermitRule))
    seed = _copy_seed(tmp_path)
    p = seed / "permit_rules.csv"
    p.write_text(p.read_text().replace("src-arunachal-eilp", "src-does-not-exist", 1))
    with pytest.raises(SeedError, match="unknown source"):
        load_seed(db, seed)
    # transaction rolled back: data still intact
    assert db.scalar(select(func.count()).select_from(PermitRule)) == before


def test_seed_fails_on_bad_status(db, tmp_path):
    seed = _copy_seed(tmp_path)
    p = seed / "permit_rules.csv"
    p.write_text(p.read_text().replace(",required,", ",maybe,", 1))
    with pytest.raises(SeedError):
        load_seed(db, seed)


def test_seed_fails_on_blank_permit_status(db, tmp_path):
    seed = _copy_seed(tmp_path)
    p = seed / "permit_rules.csv"
    p.write_text(p.read_text().replace(",required,", ",,", 1))
    with pytest.raises(SeedError, match="explicit"):
        load_seed(db, seed)


def test_seed_fails_on_duplicate_id(db, tmp_path):
    seed = _copy_seed(tmp_path)
    p = seed / "culture_cards.csv"
    lines = p.read_text().splitlines()
    p.write_text("\n".join(lines + [lines[1]]) + "\n")
    with pytest.raises(SeedError, match="Duplicate"):
        load_seed(db, seed)


def test_permit_status_has_no_default(db):
    rule = PermitRule(
        id="x",
        destination_id="ziro",
        traveller_category="domestic_indian",
        review_status="approved",
        source_id="src-osm",
    )
    db.add(rule)
    with pytest.raises(IntegrityError):
        db.commit()
    db.rollback()


def test_trip_date_constraint(db):
    user = User(email_normalized="c@example.com", password_hash="x")
    db.add(user)
    db.commit()
    db.add(
        Trip(
            user_id=user.id,
            destination_id="ziro",
            start_date=date(2027, 1, 5),
            end_date=date(2027, 1, 1),
            budget_inr=100,
            group_type="solo",
            pace="relaxed",
            interests=[],
            traveller_category="domestic_indian",
            summary="x",
            warnings=[],
            generated_by="t",
        )
    )
    with pytest.raises(IntegrityError):
        db.commit()
    db.rollback()


def test_unique_email(db):
    db.add(User(email_normalized="d@example.com", password_hash="x"))
    db.commit()
    db.add(User(email_normalized="d@example.com", password_hash="y"))
    with pytest.raises(IntegrityError):
        db.commit()
    db.rollback()


def test_migration_sql_is_current():
    from pathlib import Path

    from scripts.manage import export_sql

    path = Path(__file__).resolve().parents[2] / "migrations" / "001_initial_schema.sql"
    assert path.read_text() == export_sql(), "Run: uv run python -m scripts.manage export-sql"
