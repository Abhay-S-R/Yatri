# Feature traceability and acceptance criteria

**Demo contract:** first user = domestic Indian tourist · one destination per trip · max 7 days · Android first · offline pack is read-only.
"Implemented" means demoable end to end. A placeholder screen doesn't count.

## P0 acceptance criteria

| # | Feature | Observable acceptance | Backend | App | Tests |
|---|---|---|---|---|---|
| 1 | Email/password account + saved trips | Register, sign in, get a Bearer token; trips list shows only your trips; other users get 404 | `routers/auth.py`, `services/auth.py`, `dependencies/auth.py`, `db/repositories/trips.py` | `LoginActivity`, `RegisterActivity`, `auth/Session`, `auth/TokenStore`, `MainActivity` (My trips) | `tests/auth/*`, `ApiClientTest` |
| 2 | Destination guide + permit checklist | 4 destinations with overview, months, how to reach, permit status, documents, official link, last-verified date; unknown never shown as "not required" | `services/destinations.py`, `services/permits.py` | `MainActivity` (Explore), `DestinationActivity`, `Ui.permitCard` | `tests/destinations`, `tests/permits`, `FormatTest`, `ModelParsingTest` |
| 3 | Rule-based packing checklist | Items from trip length, season, altitude, connectivity, activities; each has a reason; tick items and add your own | `services/packing_rules.py`, checklist routes | `TripRenderer` (Packing tab), `Ui.checklistRow`, `TripActivity` | `tests/packing`, `tests/checklist` |
| 4 | AI trip planner | Fixed form → validated itinerary JSON; invalid output → error, nothing saved | `services/planner.py`, `services/llm.py` | `PlanTripActivity` (form + generating state), `logic/PlanFormValidator` | `tests/planner`, `tests/trips`, `PlanFormValidatorTest` |
| 5 | Editable itinerary | Day cards; add/edit/delete/reorder activities; save; retrieve again | `PUT /trips/{id}/days/{n}` | `DayEditActivity`, `logic/DayEditor`, `TripRenderer` (day cards) | `tests/trips/test_edit_day.py`, `DayEditorTest` |
| 6 | Offline trip pack | Download → airplane mode → reopen itinerary + checklists read-only with Offline banner | `GET /trips/{id}/offline-pack` | `offline/*` (SQLite), `OfflineDownloadsActivity`, `OfflineTripActivity` | `tests/offline`, `OfflinePackTest` |

App classes are under `app/src/main/java/com/yatri/app/`; app tests are JVM unit tests in `app/src/test/java/com/yatri/app/`.

## Original F1–F14 status

| Feature | Status in v1 |
|---|---|
| F1 Sign up / log in | **Done** (email/password; no Google sign-in) |
| F2 AI trip planner | **Done** (Gemini adapter + deterministic mock) |
| F3 Edit itinerary | **Done** (no drag-and-drop; move up/down instead) |
| F4 Destination guide | **Done** for 4 destinations |
| F5 Packing list | **Done** (rule-based; no AI extras) |
| F6 Permit/document checklist | **Done** |
| F7 Offline trip pack | **Done**, read-only (no maps/images/sync) |
| F8 SOS + share trip | Future (Phase 13) |
| F9 AI chat | Future (Phase 16) |
| F10 Weather + alerts | Future (Phase 12) |
| F11 Budget tracker | Future (Phase 17) |
| F12 Phrasebook | Future (Phase 11) |
| F13 Local stays / guides | Future (Phase 14) |
| F14 Map view | Future (Phase 15) |
