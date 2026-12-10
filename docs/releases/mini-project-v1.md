# Yatri mini-project v1

| | |
|---|---|
| App | `com.yatri.app` 0.1.0 (native Android, Java 17, minSdk 26 / targetSdk 35) |
| Backend | `yatri-backend` 0.1.0 (FastAPI, Python 3.12) |
| API | `/api/v1` |
| Seed dataset | `2026.12-2`, updated 2026-12-10. **Recheck before each demo.** |
| Destinations | Ziro Valley, Dzükou Valley, Kaza (Spiti), Majuli, Tawang, Mechuka, Champhai, Ukhrul, Agatti Island, Gurez Valley, Chitkul, Munsiyari |
| Traveller category | Domestic Indian tourists only |

## Delivered (P0)
All six feature groups: accounts and saved trips, destination guide with permit checklist, rule-based packing, AI planner, editable itinerary, read-only offline pack. See `docs/feature-traceability.md`.

## Known limitations
- Seed facts other than the ILP/entry permit rules and 112 are `needs_review`. The team must verify them (`data/research/review-log.md`).
- The Gemini adapter is implemented but hasn't been exercised against the live API in CI. Tests use a fake provider and the deterministic `mock` planner.
- Access tokens are short-lived with no refresh token; users sign in again when one expires.
- Rate limiting is in-process, so the API must run as a single instance.
- Offline copies are read-only snapshots. Re-download after edits; no sync.
- The Android app hasn't been built with Gradle or run on an emulator or device yet. Its plain-Java parts (API client, models, validators, offline pack logic) have unit tests and were run against the live backend, but the Android screens haven't been compiled. Build it in Android Studio and walk through `docs/demo-checklist.md` before release.

## Future scope
F8–F14 (SOS/share, AI chat, weather, budget tracker, phrasebook, local listings, maps) aren't implemented. They're planned as Phases 11–17 of the implementation plan.
