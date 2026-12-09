# Yatri Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Implement Yatri's six first-priority features as one reliable trip-planning flow, with reviewed data for 3–5 destinations and clear expansion seams for the original F1–F14 roadmap.

**Architecture:** Expo/React Native app calls a FastAPI backend over HTTPS. FastAPI owns password authentication, JWT verification, user-scoped authorization, AI orchestration, curated permit and packing rules, and database access. Supabase hosts Postgres; SQLite stores a read-only downloaded trip snapshot on the device.

**Tech Stack:** React Native, Expo, TypeScript, Expo SecureStore, Expo SQLite, FastAPI, Python 3.11+, Pydantic, PostgreSQL on Supabase, and a server-side Gemini adapter. Pin versions compatible with the selected Expo SDK and Python environment during Phase 2; do not use floating dependencies in the final demo build.

**Spec:** [`scoped-down-features.md`](../../../scoped-down-features.md) and [`architecture.md`](../../../architecture.md). Original feature expansion reference: [`features.md`](../../../features.md). Data sourcing evidence: [`Yatri destination data sourcing.md`](../../../reports/Yatri%20destination%20data%20sourcing.md).

## Global Constraints

- Treat all six rows in `scoped-down-features.md` as P0; do not start deferred features until the P0 acceptance path works end to end.
- Support 3–5 manually researched destinations; one destination per trip in the first release.
- Never treat missing or conflicting evidence as “no permit,” “no risk,” “no network,” or “no service.”
- Permit, emergency, season, and culture facts are curated data, not LLM output.
- Label AI-generated timing and cost values as estimates.
- Keep database credentials, JWT signing keys, and AI keys in backend secrets only.
- Enforce trip ownership in every read and write; never authorize from a client-supplied user ID.
- The offline pack is read-only, with no maps, image assets, offline edits, or synchronization in the first release.
- Do not collect Aadhaar, passport, permit application files, continuous location, or emergency contacts in the P0 build.
- Use source links, license notes, and review dates for factual seed data. Check reuse rights before copying text, images, maps, or logos.
- Keep Android device behavior as the first demo target while avoiding platform-specific assumptions in shared app logic.

## Review Focus

- An absent or conflicting permit source must remain `unknown` / `needs_confirmation`, never appear as “not required.”
- A user must not read, edit, or download another user's trip by guessing its ID.
- Invalid, incomplete, or unsafe-shaped LLM JSON must not be saved or shown as a valid trip.
- A stale or missing offline snapshot must show a clear empty/error state and must not be represented as a downloaded trip.
- A destination with missing altitude, season, or connectivity data must not trigger fabricated packing or safety claims.

---

## Implementation Order

Complete Phases 0–10 for the mini-project. Phases 11–17 are expansion tracks mapped to the original proposal; start them only after the P0 walkthrough is stable and any rubric-critical work is complete. Some expansion tracks depend on newer tables or APIs and should be separately estimated before implementation.

## Phase 0: Lock the demo contract and destination shortlist

**Outcome:** A bounded, reviewable demo definition and an agreed data set before implementation starts.

### Task 0.1: Confirm acceptance criteria and feature traceability

**Files:**
- Modify: `scoped-down-features.md`
- Modify: `architecture.md`
- Create: `docs/feature-traceability.md`

**Interfaces:**
- Consumes: the six P0 feature groups and completion target in `scoped-down-features.md`.
- Produces: acceptance criteria for each P0 feature and a mapping from P0 and original F1–F14 to the phases in this plan.

- [ ] Record the first demo user (recommend domestic traveller), one-destination trip limit, short trip limit, Android device target, and read-only offline behavior.
- [ ] Define observable acceptance criteria for login, guide/permit, packing, generation, editing, and offline reopen.
- [ ] Record which features are P0, which are future work, and that “implemented” means demoable end to end rather than a placeholder screen.
- [ ] Review and approve the destination shortlist in Task 1.1 before permit research begins.

**Exit gate:** The team can explain the exact user journey and what the first release deliberately excludes.

## Phase 1: Procure and review destination data

**Outcome:** A small source-tracked content pack for 3–5 destinations, reviewed before it is loaded into the app.

### Task 1.1: Choose and define 3–5 destinations

**Files:**
- Create: `data/research/destination-shortlist.md`

**Interfaces:**
- Produces: stable destination IDs, boundary type (village/trailhead/park/access point), initial supported traveller group, and owner for each destination.

- [ ] Select 3–5 places with different travel contexts but manageable permit research.
- [ ] For each, specify the exact access point or area rather than using a district centroid.
- [ ] Initially support one declared traveller group (recommend domestic Indian tourists); record that other eligibility cases are unsupported until researched.
- [ ] Name a data owner and a second reviewer for each destination.

### Task 1.2: Create the source register and fact collection sheet

**Files:**
- Create: `data/research/source-register.csv`
- Create: `data/research/destination-facts.csv`
- Create: `data/research/README.md`

**Interfaces:**
- Source row fields: `source_id`, publisher, title, URL, source type, retrieved date, publication/effective date, license/terms checked, permission note, attribution text.
- Fact row fields: `destination_id`, field key, value, units/category, traveller/area applicability, source ID, verified date, verified by, confidence/status, notes.
- Status values: `verified`, `needs_review`, `needs_confirmation`, `unknown`, `verify_locally`.

- [ ] Record one fact per row so sources and conflicts remain traceable.
- [ ] Separate seasonal patterns from time-sensitive notices such as a road closure.
- [ ] Keep fees blank/unknown unless they are explicitly published by the responsible authority.
- [ ] Record a license/permission decision before copying any substantial prose, photo, map, or logo.

### Task 1.3: Research destination, access, season, and altitude facts

**Files:**
- Modify: `data/research/destination-facts.csv`
- Create: `data/research/review-log.md`

**Interfaces:**
- Consumes: chosen destination IDs and source register.
- Produces: reviewed overview, state/district, coordinates, altitude with provenance, how-to-reach summary, best months, monsoon months, and dated road/access notes.

- [ ] Prefer relevant state tourism, district, park/forest, or site authorities for destination descriptions and access guidance.
- [ ] Use an official published altitude where available. Otherwise, mark a DEM-derived elevation as approximate and preserve its source/resolution.
- [ ] Cross-check altitude if it affects a packing or safety rule.
- [ ] Leave unverified road/access data unknown; do not present a seasonal pattern as a live road-status feed.

### Task 1.4: Research permits and create a reviewed eligibility matrix

**Files:**
- Modify: `data/research/destination-facts.csv`
- Modify: `data/research/review-log.md`

**Interfaces:**
- Permit matrix fields: exact area/route, traveller category, purpose if relevant, status (`required`, `conditional`, `not_required`, `unknown`), permit name, issuing authority, documents summary, steps summary, fee note, official URL, effective date, verification date, reviewer, status.

- [ ] Start with the responsible state/UT permit portal and current notification/gazette; check MHA material for central PAP/RAP restrictions.
- [ ] Verify both “required” and “not required” claims for the exact destination and supported traveller category.
- [ ] Have a second reviewer check each permit fact and link.
- [ ] If official sources conflict, contact the issuing authority where practical. Until resolved, record `needs_confirmation` and ensure the app displays a cautious status.
- [ ] Do not collect application documents or identity numbers; the feature links to the official process.
- [ ] Keep a previous rule version when its replacement/effective date is known.

**Research source starting points:** [MHA PAP/RAP FAQ](https://www.mha.gov.in/sites/default/files/FAQs-onPAPandRAP.pdf), [Arunachal eILP](https://eilp.arunachal.gov.in/), [Nagaland ILP portal](https://ilp.nagaland.gov.in/), [Mizoram ILP portal](https://ilp.mizoram.gov.in/), [Manipur ILP portal](https://manipurilponline.mn.gov.in/Index.aspx), [Lakshadweep entry permit](https://lakshadweep.gov.in/tourism/entry-permit/). These are starting points, not a substitute for destination-specific verification.

### Task 1.5: Research practical services, connectivity, and culture cards

**Files:**
- Modify: `data/research/destination-facts.csv`
- Create: `data/research/culture-cards.csv`
- Modify: `data/research/review-log.md`

**Interfaces:**
- Service facts: nearest ATM/fuel/hospital, contact/link when verified, service type, checked date and caveat.
- Connectivity facts: operator, approximate area/route, source date, and uncertainty note.
- Culture card fields: destination, type, original summary, source ID, review status, reviewer/date, permission/sensitivity note.

- [ ] Use `112` as the national fallback from MHA; add local numbers only from an appropriate authority and after rechecking.
- [ ] Use data.gov.in or district/health sources as candidate hospital data, then verify operational status and capability before calling a facility emergency-capable.
- [ ] OSM may identify candidate coordinates/POIs; observe ODbL attribution and verify important entries. Missing map data is not evidence that a service does not exist.
- [ ] Use provider/TRAI maps only as dated indicators of coverage, never as a promise of signal.
- [ ] Write culture cards in original wording from public visitor information. Seek local review for etiquette and omit private, sacred, restricted, or sensitive knowledge without consent.
- [ ] Record attribution and reuse permission for every asset proposed for display.

**Source starting points:** [MHA ERSS-112](https://www.mha.gov.in/emergency-response-support-system-erss), [National Hospital Directory](https://data.gov.in/catalog/hospital-directory-national-health-portal), [TRAI Network Anubhav](https://anubhav.trai.gov.in/citizen/my-speed/network-map), [OSM copyright/license](https://www.openstreetmap.org/copyright), [Incredible India terms](https://www.incredibleindia.gov.in/en/terms-of-use), [UNESCO ethical principles](https://ich.unesco.org/en/sustainable-development-and-ich-00866).

### Task 1.6: Approve and freeze the first seed dataset

**Files:**
- Create: `data/seed/destinations.csv`
- Create: `data/seed/permit_rules.csv`
- Create: `data/seed/culture_cards.csv`
- Create: `data/seed/sources.csv`
- Modify: `data/research/review-log.md`

**Interfaces:**
- Consumes: approved research sheet rows.
- Produces: normalized import files for Phase 2; no unsupported facts are silently coerced to defaults.

- [ ] Have the data owner and second reviewer sign off safety- and permit-related rows.
- [ ] Include unknown/needs-confirmation status where evidence is incomplete.
- [ ] Check all outbound URLs open and point to the responsible authority.
- [ ] Freeze a versioned seed snapshot for demo builds and record when it must be rechecked.

**Exit gate:** Every displayed permit/safety fact can be traced from app record to source and reviewer; unresolved items display uncertainty.

## Phase 2: Repository foundation and database schema

**Outcome:** Buildable app/backend skeleton, reproducible local setup, versioned Postgres schema, and importable seed data.

### Task 2.1: Create the project layout and local development setup

**Files:**
- Create: `app/` Expo TypeScript project and lockfile
- Create: `backend/` FastAPI project and Python dependency lock
- Create: `.github/workflows/ci.yml`
- Create: `.env.example` files (no secrets)
- Create: root `README.md`

**Interfaces:**
- App produces a running shell screen and typed API client.
- Backend produces `/api/v1/health` and configuration validation.

- [ ] Pin compatible dependency versions and commit lockfiles.
- [ ] Add lint, formatting, and test commands for both app and backend to the README.
- [ ] Add CI that installs from lockfiles and runs backend tests plus app typecheck/lint/tests on pull requests.
- [ ] Keep local, test, and demo environment variables separate.
- [ ] Confirm an Android device can run the Expo shell and a local API request can reach FastAPI.

### Task 2.2: Define migrations and data repositories

**Files:**
- Create: `backend/migrations/001_initial_schema.sql`
- Create: `backend/app/db/connection.py`
- Create: `backend/app/db/repositories/`
- Create: `backend/tests/db/`

**Interfaces:**
- Tables and ownership/data shapes follow Section 6 of `architecture.md`: users, destinations, destination_fact_sources, permit_rules, culture_cards, sources, trips, trip_days, checklist_items.
- Repositories expose typed operations to routers/services; routers do not embed raw SQL policy decisions.

- [ ] Write schema/migration tests before implementing repository functions.
- [ ] Add foreign keys, unique normalized email, date/ownership constraints, indexes for `user_id` and destination lookup.
- [ ] Link every safety-, permit-, season-, and access-relevant destination value to one or more source records; allow conflicting evidence to coexist until reviewed.
- [ ] Keep permit status and review status explicit; forbid a default from converting NULL to `not_required`.
- [ ] Import seed data transactionally and fail loudly on duplicate IDs, missing sources, or malformed statuses.
- [ ] Verify that a clean database can migrate and load the same seed snapshot repeatedly without duplicates.

### Task 2.3: Add a small shared mobile design system

**Files:**
- Create: `app/src/theme/tokens.ts`
- Create: `app/src/components/Button.tsx`
- Create: `app/src/components/Card.tsx`
- Create: `app/src/components/ChecklistRow.tsx`
- Create: `app/src/components/StatusBanner.tsx`
- Create: `app/src/components/ScreenState.tsx`
- Create: `app/src/__tests__/components/`

**Interfaces:**
- Screens consume shared color, spacing, typography, button, card, checklist, alert, loading, empty, and error components.

- [ ] Set the forest-green / warm-neutral visual direction from `features.md`, while treating colors as tokens that can be adjusted.
- [ ] Keep touch targets at least 44 px and use consistent spacing and type scales.
- [ ] Add component checks for labels, disabled/loading state, and visible error/empty states.
- [ ] Match the Figma components if a team mockup exists; otherwise keep this system minimal and document the selected tokens.

## Phase 3: Backend authentication and user ownership

**Outcome:** First-party email/password registration and login with authenticated, user-scoped trip operations.

### Task 3.1: Implement registration and login

**Files:**
- Create: `backend/app/routers/auth.py`
- Create: `backend/app/services/auth.py`
- Create: `backend/app/schemas/auth.py`
- Modify: `backend/app/main.py`
- Create: `backend/tests/auth/test_register_login.py`

**Interfaces:**
- `POST /api/v1/auth/register` accepts normalized email and password; returns a minimal user record.
- `POST /api/v1/auth/login` returns `{access_token, token_type: "bearer"}`.
- `get_current_user` verifies JWT signature/expiry and returns the UUID in `sub`.

- [ ] Write tests for successful signup/login, duplicate email, wrong password, expired token, malformed token, and JWT subject parsing.
- [ ] Hash passwords with an established Argon2id implementation; never persist or log plaintext passwords.
- [ ] Read signing secret from backend environment, reject missing/weak configuration outside local test mode, and restrict accepted algorithm.
- [ ] Use a short-lived access token for the MVP; expiration requires re-login. Refresh/revocation is a future capability.
- [ ] Add basic registration/login rate limits or a documented simple protection appropriate to the demo deployment.

### Task 3.2: Enforce ownership in repositories and routes

**Files:**
- Modify: `backend/app/db/repositories/`
- Create: `backend/app/dependencies/auth.py`
- Create: `backend/tests/auth/test_ownership.py`

**Interfaces:**
- All private repository methods take authenticated `user_id` and record ID, or an authenticated context carrying `user_id`.

- [ ] Write tests proving user A cannot read, update, list, or offline-download user B's trip/checklist by guessing IDs.
- [ ] Apply ownership in the database query (`WHERE id = :id AND user_id = :user_id` or joined equivalent), not only after loading a record.
- [ ] Return the same not-found behavior for absent and non-owned records.
- [ ] Keep custom JWT identity separate from Supabase Auth identity; if a privileged database role is used, do not rely on RLS to replace FastAPI ownership checks.

**Exit gate:** Authenticated requests have a server-derived user ID, and ownership tests pass for all private access paths.

## Phase 4: Destination guide, provenance, and permit checklist

**Outcome:** A public destination catalog and source-backed permit guidance for the reviewed seed destinations.

### Task 4.1: Import and expose destination records

**Files:**
- Create: `backend/app/routers/destinations.py`
- Create: `backend/app/services/destinations.py`
- Create: `backend/app/schemas/destinations.py`
- Create: `backend/tests/destinations/`
- Create: `app/src/screens/ExploreScreen.tsx`
- Create: `app/src/screens/DestinationScreen.tsx`

**Interfaces:**
- `GET /api/v1/destinations` returns supported public summaries.
- `GET /api/v1/destinations/{destination_id}` returns guide, eligible permit summary, culture cards, sources/verification dates.

- [ ] Test public list/detail, unknown destination, missing optional fields, and safe rendering of long source text.
- [ ] Import only reviewed facts and include `review_status` and provenance in responses.
- [ ] Display “unknown / verify locally” for unresolved permit conditions and do not expose a false “no permit” answer.
- [ ] Show official-source link and last-verified date beside permit guidance.
- [ ] Show culture cards only when approved for public display; link to sources and preserve attribution requirements.
- [ ] Include loading, empty, and error states in mobile screens.

### Task 4.2: Build and test permit-rule evaluation

**Files:**
- Create: `backend/app/services/permits.py`
- Create: `backend/tests/permits/test_rule_resolution.py`

**Interfaces:**
- `resolve_permit(destination_id, traveller_category, date) -> PermitDecision` returns status, explanation, documents, official URL, source, and verified date.

- [ ] Test required, conditional, explicitly not-required, unknown, expired, and conflicting-source cases.
- [ ] Keep supported traveller category explicit; do not use a single state boolean.
- [ ] If no rule matches the user's category or area, return unknown, not not-required.
- [ ] Add a prominent permit card to the trip overview for required/conditional/unresolved cases.

## Phase 5: Trip domain and AI itinerary generation

**Outcome:** The user can request a bounded one-destination itinerary and receive a validated saved trip.

### Task 5.1: Define trip request/response schemas and generation policy

**Files:**
- Create: `backend/app/schemas/trips.py`
- Create: `backend/app/services/llm.py`
- Create: `backend/app/services/planner.py`
- Create: `backend/tests/planner/`

**Interfaces:**
- `POST /api/v1/trips/generate` accepts destination ID, start/end dates, budget, group type, pace, and interests.
- Provider adapter returns a candidate `Itinerary`; planner validates and saves only valid output.

- [ ] Write schema tests for complete valid itinerary and malformed/missing fields.
- [ ] Enforce one destination and the short-trip cap from Phase 0 before calling the model.
- [ ] Load factual context from the selected destination and approved source-backed records.
- [ ] Define a bounded prompt that says to avoid unsupported permit/safety/connectivity facts and to use estimates for cost/timing.
- [ ] Keep provider/model/API key configuration behind `llm.py`; only FastAPI can call it.
- [ ] Handle timeout, rate limit, malformed JSON, provider outage, and one validation retry; fail with a friendly error after the retry.
- [ ] Do not include passports, sensitive personal data, or unrelated user records in the prompt.

### Task 5.2: Persist generated trip and day records

**Files:**
- Create: `backend/app/routers/trips.py`
- Create: `backend/app/services/trips.py`
- Modify: `backend/app/db/repositories/`
- Create: `backend/tests/trips/test_generate_and_read.py`

**Interfaces:**
- Generated trips, days, warnings, and estimates persist under the authenticated user.
- `GET /api/v1/trips` lists only the current user’s trips.
- `GET /api/v1/trips/{trip_id}` returns that user's full trip.

- [ ] Test save-and-read round trip, valid ownership, empty trip list, and database failure handling.
- [ ] Attach curated permit checklist after AI generation; never accept a permit claim from the LLM.
- [ ] Store estimate labels/metadata so UI can display “AI estimate.”
- [ ] Apply per-user generation rate limit and avoid cross-user cache leakage if request caching is added.

## Phase 6: Deterministic packing rules and checklist management

**Outcome:** Permit/document and packing checklists are assembled from approved facts and explicit rules.

### Task 6.1: Implement the packing rule table and evaluator

**Files:**
- Create: `backend/app/services/packing_rules.py`
- Create: `backend/app/schemas/checklist.py`
- Create: `backend/tests/packing/test_rules.py`

**Interfaces:**
- `build_packing_list(trip, destination_facts) -> list[ChecklistItem]` evaluates only known facts and selected activities.

- [ ] Write rule tests for always-pack items, altitude threshold, monsoon, winter, trekking, religious sites, weak connectivity, and trip length.
- [ ] If a trigger input is unknown, do not claim the trigger is false; add only unconditional items and retain uncertainty where relevant.
- [ ] Keep every generated item explainable with a reason/source kind.
- [ ] Keep optional AI packing extras out of P0; if later enabled, cap them and label them as suggestions.

### Task 6.2: Persist and serve checklist items

**Files:**
- Modify: `backend/app/routers/trips.py`
- Create: `backend/app/routers/checklist.py`
- Create: `backend/tests/checklist/`

**Interfaces:**
- Generation creates packing, permit, and document checklist rows.
- `PATCH /api/v1/trips/{trip_id}/checklist/{item_id}` updates a checked value for an owned trip.
- `POST /api/v1/trips/{trip_id}/checklist` may add a user item if retained in Phase 0 acceptance.

- [ ] Test item creation, toggle, ownership rejection, idempotent update, and checklist retrieval after app restart.
- [ ] Keep generated-source, curated, and user-added items distinguishable.
- [ ] Add categorized checklist UI and progress indicator.

## Phase 7: Mobile trip flow and itinerary editing

**Outcome:** All P0 backend capabilities form one usable mobile flow with clear states.

### Task 7.1: Implement app auth and API client

**Files:**
- Create: `app/src/api/client.ts`
- Create: `app/src/auth/AuthProvider.tsx`
- Create: `app/src/auth/tokenStore.ts`
- Create: `app/src/screens/LoginScreen.tsx`
- Create: `app/src/screens/RegisterScreen.tsx`
- Create: `app/src/screens/HomeScreen.tsx`
- Create: `app/src/navigation/`
- Create: `app/src/__tests__/auth/`

**Interfaces:**
- API client injects the current access token; screens consume typed auth and API methods.

- [ ] Test token present/absent behavior and login error states.
- [ ] Store/remove access token via SecureStore; do not persist passwords.
- [ ] Handle expired token by clearing local auth state and showing re-login path.
- [ ] Provide guest read-only browsing if it remains in Phase 0 acceptance.
- [ ] Add Home, Trips, Explore, and Profile navigation shells; only build screen behavior included in P0.

### Task 7.2: Implement plan form, generation, and trip overview

**Files:**
- Create: `app/src/screens/PlanTripScreen.tsx`
- Create: `app/src/screens/GeneratingScreen.tsx`
- Create: `app/src/screens/TripOverviewScreen.tsx`
- Create: `app/src/components/DayCard.tsx`
- Create: `app/src/__tests__/trip-flow/`

**Interfaces:**
- Plan form calls `POST /api/v1/trips/generate`; trip overview consumes the saved trip response or `GET /trips/{id}`. Core views are Home, Explore/destination, Plan, Generating, Trip Overview, Day Detail, Packing/Permits, and Offline Downloads.

- [ ] Test required fields and trip bounds in the form before submit.
- [ ] Show generation progress, provider error/retry, and saved-trip success states.
- [ ] Show dates, budget estimate, warnings, permit card, itinerary, and packing/permit checklist tabs or sections.
- [ ] Display source and verification date for permit guidance; clearly label estimated cost/timing.

### Task 7.3: Implement simple day editing and save behavior

**Files:**
- Create: `app/src/screens/DayDetailScreen.tsx`
- Modify: `backend/app/routers/trips.py`
- Create: `backend/tests/trips/test_edit_day.py`
- Create: `app/src/__tests__/day-edit/`

**Interfaces:**
- `PUT /api/v1/trips/{trip_id}/days/{day_no}` replaces that day's validated activity list.

- [ ] Test valid edit, invalid activity, absent day, and another user's trip.
- [ ] Implement add/edit/delete activity controls; skip drag-and-drop and day regeneration unless explicitly added to the scope.
- [ ] Disable duplicate submits while saving and preserve the last confirmed server version after failure.

**Exit gate:** A signed-in user can browse, generate, read, edit, and retrieve a trip with both checklists on Android.

## Phase 8: Read-only offline trip pack

**Outcome:** A user can download an owned trip and reopen it in airplane mode without confusing cache state with live server state.

### Task 8.1: Implement offline-pack API

**Files:**
- Create: `backend/app/schemas/offline.py`
- Modify: `backend/app/routers/trips.py`
- Create: `backend/tests/offline/test_pack_endpoint.py`

**Interfaces:**
- `GET /api/v1/trips/{trip_id}/offline-pack` returns a versioned, compact snapshot for the current user.

- [ ] Test correct payload, ownership, missing trip, version field, and no sensitive user fields in output.
- [ ] Include only trip, days/activities, checklist, and minimum destination facts needed to display the saved trip.

### Task 8.2: Implement local SQLite snapshot lifecycle

**Files:**
- Create: `app/src/offline/database.ts`
- Create: `app/src/offline/tripRepository.ts`
- Create: `app/src/screens/OfflineDownloadsScreen.tsx`
- Create: `app/src/__tests__/offline/`

**Interfaces:**
- Download operation replaces a snapshot transactionally; offline read returns a local trip or a precise missing-cache result.

- [ ] Test successful download, replacement/update, invalid payload rejection, no snapshot, airplane-mode read, and logout cache policy.
- [ ] Show a downloaded marker and a clear Offline banner.
- [ ] Keep offline screens read-only and indicate the saved snapshot time.
- [ ] Do not implement map tiles, images, edits, or pending-sync queue in this phase.

**Exit gate:** On a real Android phone, download one trip, enable airplane mode, and reopen the itinerary/checklists from SQLite.

## Phase 9: Integration, security review, and demo readiness

**Outcome:** The six-feature acceptance path works on a real device and the data/AI limits are visible to users.

### Task 9.1: Run backend and app verification suites

**Files:**
- Modify: `backend/tests/`
- Modify: `app/src/__tests__/`
- Modify: `README.md`

- [ ] Run backend tests and lint from the documented clean setup.
- [ ] Run app typecheck, lint, and test commands from the documented clean setup.
- [ ] Run end-to-end API tests for register → generate → edit → checklist → offline pack.
- [ ] Verify user A cannot access user B data through every route.
- [ ] Verify source links and uncertainty display for all seed destinations.
- [ ] Test invalid AI output and model unavailability without losing already saved trips.

### Task 9.2: Exercise real-device demo and failure states

**Files:**
- Create: `docs/demo-checklist.md`
- Modify: `README.md`

- [ ] Test registration/login, network loss during generation, API unavailable, expired token, empty destination list, and missing offline snapshot.
- [ ] Test download/reopen in airplane mode on the target Android device.
- [ ] Confirm no secrets appear in app bundle, logs, screenshots, or seed files.
- [ ] Confirm P0 acceptance flow, current data review date, Android build, and fallback demo plan.
- [ ] Recheck permit and emergency facts immediately before the demo; label any unresolved facts clearly.

### Task 9.3: Freeze the first mini-project release

**Files:**
- Modify: `README.md`
- Create: `docs/releases/mini-project-v1.md`

- [ ] Record app/backend version, seed dataset version, supported destinations/traveller category, known limitations, and demo steps.
- [ ] Move unimplemented original features to future scope; do not count placeholder screens as delivered features.

### Task 9.4: Deploy and rehearse the demo build

**Files:**
- Create: `docs/deployment.md`
- Modify: `.github/workflows/ci.yml`
- Modify: `README.md`

- [ ] Deploy FastAPI to the selected host using HTTPS and backend-only secrets; select the host after checking free-tier limits and sleep/cold-start behavior.
- [ ] Configure the Android app with the demo API base URL without embedding private keys.
- [ ] Run database migration and approved seed import against the demo environment.
- [ ] Produce an installable Android build and document how to install, configure, and roll it back.
- [ ] Rehearse the entire P0 demo on the actual target phone and network conditions.

## Phase 10: P0 acceptance gate

Do not begin original-feature expansion until the complete acceptance path passes:

1. Register/sign in with email/password.
2. Browse a supported destination and its source-backed guide/permit summary.
3. Generate a short trip for one destination.
4. See an editable itinerary plus deterministic packing and permit/document checklists.
5. Save and retrieve the trip with user ownership enforced.
6. Download the trip and reopen it offline, read-only, on a real Android device.

## Original Feature Expansion Tracks

Every original ID from `features.md` is mapped below. Treat each track as a separately scoped follow-on; add schema migrations and backward-compatible API changes instead of widening the MVP tables ad hoc.

## Phase 11: Curated content scale-up and culture depth (F4, F12)

**Outcome:** Increase destination coverage and add an optional phrasebook without weakening provenance review.

- [ ] Raise seed coverage from 3–5 toward 20–25 only after assigning data owners and a review cadence.
- [ ] Add a small editorial workflow for draft → review → approved → expired facts.
- [ ] Expand culture-card types (community, etiquette, festival, food, phrase) and add a phrasebook UI with transliteration/audio only if licensed or recorded with permission.
- [ ] Add source conflict/version history and an admin-safe content correction path.
- [ ] Add metrics for culture-card views only if SDG reporting requires them and consent/privacy behavior is documented.

## Phase 12: Weather and seasonal alerts (F10)

**Outcome:** Show a time-bounded forecast and distinguish it from seasonal climate guidance.

- [ ] Add a weather adapter, provider attribution, request cache, and timeout/failure behavior.
- [ ] Show live forecast only within provider horizon; use season notes for farther dates.
- [ ] Store no forecast as permanent destination truth.
- [ ] Test stale cache, provider outage, missing coordinates, and trip dates outside forecast horizon.

## Phase 13: SOS and trip sharing (F8)

**Outcome:** Add separately reviewed emergency and sharing flows without claiming message delivery.

- [ ] First add optional emergency contacts with user consent and secure handling.
- [ ] Add a long-press SOS that opens a prefilled SMS; explain that the user sends it and delivery is not guaranteed.
- [ ] Add 112 call action and verify local helplines with their authorities.
- [ ] Add read-only sharing only with expiring/revocable random share tokens, explicit user consent, and non-guessable URLs.
- [ ] Test permission denial, no SMS app/SIM, location unavailable, canceled SMS, expired share link, and revoked link.

## Phase 14: Local listings (F13)

**Outcome:** Add vetted local stays/guides without implying endorsement or availability guarantees.

- [ ] Define data consent, listing submission, verification, contact ownership, and removal workflow.
- [ ] Capture provider name, category, location, contact, price range/date, source/consent, and last verified date.
- [ ] Start with manually approved listings; no booking or payment processing.
- [ ] Add attribution and `support_local` display rules.

## Phase 15: Map and route display (F14)

**Outcome:** Display stops and route information using a provider/data license that permits the intended use.

- [ ] Select map SDK/provider and review terms, attribution, offline behavior, and cost before implementation.
- [ ] Add stop coordinates and an ordered route line; label routes as illustrative unless routing data is verified.
- [ ] Test missing coordinates, unsupported regions, and map provider failure.
- [ ] Scope offline tiles as a separate project after a license/storage review.

## Phase 16: AI chat assistant (F9)

**Outcome:** Add trip-context Q&A that answers from approved sources and defers when evidence is missing.

- [ ] Define a small chat request/response schema, per-user limits, and retention policy.
- [ ] Retrieve only the current user's trip and linked approved destination facts.
- [ ] Return citations/source links for factual answers and “verify locally” when the database has no answer.
- [ ] Test prompt injection, cross-user context leakage, unsupported answers, and provider outage.

## Phase 17: Budget tracking and larger offline capability (F11, F7 expansion)

**Outcome:** Add actual spend/group split and, separately, richer offline editing only if justified.

- [ ] Add expense records by trip/category/creator, currency/date, and group member only after defining multi-user trip ownership.
- [ ] Specify split rounding, deletion/edit history, and privacy rules before implementation.
- [ ] For offline edits, define conflict resolution and a visible pending-sync state; do not silently apply last-write-wins where users may overwrite each other.
- [ ] Treat image downloads and map tiles as separate cache policies with size limits and removal controls.

## Phase 18: SDG and project-impact measurement (proposal metrics)

**Outcome:** Measure only impact claims that the team can define, collect, and explain honestly.

- [ ] Define the responsible-score formula and data provenance before displaying a score; otherwise remove the score from the UI/demo.
- [ ] If F13 listings exist, count distinct local businesses suggested per itinerary and distinguish suggestions from bookings or income generated.
- [ ] If culture cards exist, count views with a minimal privacy-preserving event model and document retention/consent.
- [ ] If F8 safety checklist exists, measure checklist completion without collecting background location.
- [ ] Write one metric definition per SDG claim and test calculation against hand-checked examples.
- [ ] Report proxy measures as proxies; do not claim they prove SDG impact or local economic benefit.

## F1–F14 Traceability

| Original feature | Planned phase |
|---|---|
| F1 Sign up / log in | Phase 3 |
| F2 Trip planner (AI) | Phase 5 |
| F3 Edit itinerary | Phase 7 |
| F4 Destination guide | Phases 1 and 4; scale-up in Phase 11 |
| F5 Smart packing list | Phase 6 |
| F6 Permit/document checklist | Phases 1 and 4 |
| F7 Offline trip pack | Phase 8; richer sync/assets in Phase 17 |
| F8 SOS + share trip | Phase 13 |
| F9 AI chat | Phase 16 |
| F10 Weather + alerts | Phase 12 |
| F11 Budget tracker | Phase 17 |
| F12 Phrasebook | Phase 11 |
| F13 Local stays and guides | Phase 14 |
| F14 Map view | Phase 15 |

Bookings/payments, user reviews, and live government road-status feeds were explicitly out of scope in `features.md`; create separate product/security plans before considering them.

## Verification Commands to Establish in Phase 2

The repository currently has project documents but no app/backend source tree or configured test commands. Phase 2 must establish and document exact commands. Expected command families are:

```powershell
Set-Location backend
pytest
```

```powershell
Set-Location app
npm run typecheck
npm run lint
npm test -- --runInBand
```

Adjust scripts to the selected Expo test setup and package manager; record the final commands in the root README. CI should run the same commands on every pull request.

## Self-Review

- **Spec coverage:** Phases 3–8 deliver the six P0 feature groups; Phase 1 covers data procurement; Phases 11–17 map every original F1–F14 expansion track.
- **Dependencies:** Data and source provenance precede guide, permit, packing, and AI features. Auth precedes private trip persistence. The offline pack depends on persisted trip/checklist APIs.
- **Security:** Auth tests include expiry and ownership; AI tests reject invalid output; external-data terms and uncertainty are part of data acceptance.
- **Risk coverage:** Conflicting permit records, missing data, provider failure, absent cache, user isolation, and real-device airplane-mode behavior are explicit review cases.
- **Scope control:** No P1/P2 track begins before the P0 gate. Bookings, reviews, and live road feeds remain separately out of scope.
