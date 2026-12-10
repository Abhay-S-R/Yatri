# Yatri: AI trip planner for remote and offbeat India

A mini-project that implements the six P0 features in [`scoped-down-features.md`](scoped-down-features.md), following [`architecture.md`](architecture.md) and the [implementation plan](docs/superpowers/plans/2026-12-10-yatri-implementation-plan.md).

A domestic traveller can sign in, browse 12 researched remote destinations with source-backed permit guidance, generate a short AI itinerary, edit it, use rule-based packing and permit checklists, and download the trip for offline, read-only use.

```
app/        Native Android app (Java 17, Android SDK 35, Material Components)
backend/    FastAPI + SQLAlchemy + Postgres/SQLite, Argon2id + JWT auth, Gemini adapter
data/seed/  Frozen, source-tracked destination dataset imported by the backend
data/research/  Research sheets, source register, review log
docs/       Traceability, demo checklist, deployment, release notes
```

## Quick start (local)

**Requirements:** Python 3.11+ with [uv](https://docs.astral.sh/uv/), and Android Studio (Ladybug or newer, bundled JDK 17, Android SDK 35) with an emulator or a phone.

### Backend

```bash
cd backend
```

```bash
uv sync
```

```bash
uv run python -m scripts.manage seed
```

```bash
uv run uvicorn app.main:app --reload --host 0.0.0.0 --port 8000
```

By default the backend uses SQLite (`backend/yatri.db`) and the **mock** planner, so it runs without any keys. To use Gemini, copy `backend/.env.example` to `backend/.env` and set `YATRI_LLM_PROVIDER=gemini` and `YATRI_GEMINI_API_KEY`. To use Postgres/Supabase, set `YATRI_DATABASE_URL` (see [docs/deployment.md](docs/deployment.md)).

API docs: http://localhost:8000/docs · Health: http://localhost:8000/api/v1/health

### App (Android, Java)

Open the `app/` folder in Android Studio (**File → Open → `app`**). It's a single-module Gradle project (AGP 8.7, Gradle 8.9). The repo ships `gradle/wrapper/gradle-wrapper.properties` but not the wrapper jar or scripts. Android Studio uses Gradle 8.9 on its own; to get `./gradlew` for the command line, run `gradle wrapper --gradle-version 8.9` once inside `app/`.

Run the `app` configuration on an emulator. By default the app calls `http://10.0.2.2:8000`, which is the host machine as seen from the Android emulator. For a phone on the same Wi-Fi, pass your laptop's address:

```bash
cd app && ./gradlew installDebug -PyatriApiUrl=http://192.168.1.20:8000
```

Or put `yatriApiUrl=http://192.168.1.20:8000` in `~/.gradle/gradle.properties`. The URL is public and is the only server setting the app holds. Debug builds allow plain HTTP; release builds allow HTTPS only.

## Tests and checks

| Where | Command | What it covers |
|---|---|---|
| backend | `uv run pytest` | 107 tests: auth/JWT, ownership isolation, seed import, enrichment helpers, permit resolution, packing rules, planner validation/retry, trips, editing, checklist, offline pack, end-to-end flow |
| backend | `uv run ruff check . && uv run ruff format --check .` | Lint + format |
| app | `./gradlew assembleDebug` | Compiles the Android app |
| app | `./gradlew testDebugUnitTest` | 33 JVM tests: API client against a local HTTP server (errors, 401 handling, bearer token), model parsing (including JSON `null`), offline pack validation and split/join, plan form validation, day editing, formatting |

CI ([.github/workflows/ci.yml](.github/workflows/ci.yml)) runs all of these. It also migrates and seeds a real Postgres twice to check that seeding is idempotent.

If you change `backend/app/db/models.py`, regenerate the SQL migration (a test fails if it's stale):

```bash
cd backend && uv run python -m scripts.manage export-sql
```

## API

All under `/api/v1`. Errors always look like `{"error": {"code", "message"}}`.

| Method | Path | Auth |
|---|---|---|
| GET | `/health` | – |
| POST | `/auth/register`, `/auth/login` | – |
| GET | `/destinations`, `/destinations/{id}` | – |
| POST | `/trips/generate` | Bearer |
| GET | `/trips`, `/trips/{id}` | Bearer |
| PUT | `/trips/{id}/days/{day_no}` | Bearer |
| PATCH / DELETE | `/trips/{id}/checklist/{item_id}` | Bearer |

`PATCH` can also be sent as `POST` with `X-HTTP-Method-Override: PATCH`, for HTTP stacks that can't send PATCH (`java.net.HttpURLConnection`). Only POST → PATCH is honoured.
| POST | `/trips/{id}/checklist` | Bearer |
| GET | `/trips/{id}/offline-pack` | Bearer |

## Design rules the code enforces

- **Permits never default to "not required".** A missing rule returns `unknown`. A rule that's unreviewed, conflicting, unverified, or not yet in effect returns `needs_confirmation`. The database has no default for permit status, and the seed importer rejects blanks.
- **Ownership lives in SQL.** Every private query filters by trip ID and the user ID from the JWT `sub`. Absent and non-owned trips both return the same 404.
- **AI output is validated before saving.** Strict Pydantic schema, exact day count, one retry, then a clear error, and nothing is saved. Extra fields from the model (e.g. a permit claim) are dropped. Permits, emergency info and packing items come only from curated data and rules.
- **Unknown inputs don't silently skip safety items.** Unknown altitude, season or connectivity adds an explicit "not verified" packing item.
- **The offline pack is atomic and read-only.** It's stored in device SQLite (`SQLiteOpenHelper`) inside one transaction, so a failed download keeps the previous copy. A corrupt or partial copy is shown as "not available offline", and signing out deletes downloaded trips.
- **Secrets stay on the server.** The app only knows the public API URL. The access token is stored in `EncryptedSharedPreferences` (Android Keystore key). If the keystore is unavailable, it's kept in memory only, never as plaintext. Passwords are never stored.

## Data status (read before demoing)

The seed covers **12 remote destinations**: Ziro Valley, Dzükou Valley, Kaza (Spiti), Majuli, Tawang, Mechuka, Champhai, Ukhrul, Agatti Island, Gurez Valley, Chitkul, and Munsiyari. ILP/entry permit rules and the 112 emergency number come from the official sources cited in `research_notes/` and `data/seed/sources.csv`. Coordinates, altitude, seasons, services and culture cards are OSM/Open-Meteo/desk-research values marked `needs_review`, and the team still has to verify them. The sign-off checklist is in [data/research/review-log.md](data/research/review-log.md).

## Docs

- [Feature traceability and acceptance](docs/feature-traceability.md)
- [Demo checklist](docs/demo-checklist.md)
- [Deployment](docs/deployment.md)
- [Release notes v1](docs/releases/mini-project-v1.md)
