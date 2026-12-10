"""Usage (from backend/):
uv run python -m scripts.manage init-db      # create tables (SQLite/Postgres)
uv run python -m scripts.manage seed         # load data/seed/*.csv transactionally
uv run python -m scripts.manage export-sql   # regenerate migrations/001_initial_schema.sql
"""

import sys
from pathlib import Path

from sqlalchemy.dialects import postgresql
from sqlalchemy.schema import CreateIndex, CreateTable

from app.config import get_settings
from app.db.connection import create_schema, get_engine, get_session
from app.db.models import Base
from app.db.seed import load_seed


def export_sql() -> str:
    dialect = postgresql.dialect()
    parts = [
        "-- Generated from app/db/models.py by `python -m scripts.manage export-sql`.",
        "-- Do not edit by hand.",
        "BEGIN;",
    ]
    for table in Base.metadata.sorted_tables:
        parts.append(str(CreateTable(table).compile(dialect=dialect)).strip() + ";")
        for index in sorted(table.indexes, key=lambda i: i.name or ""):
            parts.append(str(CreateIndex(index).compile(dialect=dialect)).strip() + ";")
    parts.append("COMMIT;")
    return "\n\n".join(parts) + "\n"


def main(cmd: str) -> None:
    if cmd == "init-db":
        create_schema(get_engine())
        print("Schema created.")
    elif cmd == "seed":
        create_schema(get_engine())
        db = next(get_session())
        print(load_seed(db, get_settings().seed_dir))
    elif cmd == "export-sql":
        out = Path(__file__).resolve().parents[1] / "migrations" / "001_initial_schema.sql"
        out.write_text(export_sql())
        print(f"Wrote {out}")
    else:
        print(__doc__)
        sys.exit(1)


if __name__ == "__main__":
    main(sys.argv[1] if len(sys.argv) > 1 else "")
