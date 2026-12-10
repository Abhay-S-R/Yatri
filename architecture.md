# Yatri Mini-Project Architecture

**Status:** Proposed architecture for the first-priority scope in [`scoped-down-features.md`](scoped-down-features.md).  
**Target:** Android demo first, as a native Java Android app.  
**Data scope:** 3–5 manually researched destinations.

## 1. Goals and boundaries

Build one complete flow: a user signs in, chooses a supported destination, generates an itinerary, reviews permit and packing checklists, edits and saves the trip, downloads it, and can reopen it offline.

The architecture supports the six feature groups marked **P0** in the scoped-down feature list:

1. Email/password account and saved trips.
2. Destination guide with permit checklist.
3. Rule-based packing checklist.
4. AI trip planner.
5. Editable itinerary.
6. Read-only offline trip pack.

### Non-goals for this version

No Google/social sign-in, AI chat, SOS or trip-sharing link, live weather, expense splitting, standalone phrasebook, local-business marketplace, map view or tiles, bookings, reviews, or live road-status feed. Offline editing and conflict resolution are also deferred.

### Decisions and assumptions

- The team wants to implement a basic first-party email/password login for learning. FastAPI owns login and issues its own Bearer JWT. Supabase is used for Postgres hosting, not Supabase Auth.
- The mobile app does not connect directly to Postgres, Supabase Data API, or the AI provider. All user-specific data access goes through FastAPI.
- A trip has one destination in this version. Seed only 3–5 destinations and set a short trip-length cap for the demo.
- Permit and destination facts are curated records. The AI may use those records to shape the itinerary but cannot make up permit or emergency facts.
- Offline packs are read-only snapshots of a saved trip and its checklists in local SQLite. No images, map tiles, offline changes, or sync queue are needed in the first release.
- Unknown or conflicting facts stay marked unknown / needs confirmation. Missing data must never mean “no permit” or “no risk.”

## 2. System overview

```mermaid
flowchart LR
  subgraph Mobile[Native Android app - Java]
    Screens[Home, destination, planner, trip, packing]
    Client[API client - HTTPS + Bearer token]
    Secure[EncryptedSharedPreferences - access token]
    Local[SQLite - downloaded trip snapshot]
    Screens --> Client
    Client <--> Secure
    Screens <--> Local
  end

  subgraph API[FastAPI backend]
    Routes[Auth, destination, trip, checklist, offline-pack routes]
    Auth[JWT verification + user ownership checks]
    Planner[Planner service + Pydantic validation]
    Rules[Permit attachment + packing rules]
    Routes --> Auth
    Routes --> Planner
    Routes --> Rules
  end

  DB[(Postgres on Supabase)]
  LLM[Gemini API through server-side adapter]

  Client -->|HTTPS JSON| Routes
  Auth --> DB
  Planner --> DB
  Planner -->|verified facts + constrained request| LLM
  Planner --> Rules
  Rules --> DB
```

## 3. Component responsibilities

| Component | Responsibility | Must not do |
|---|---|---|
| Android app (Java) | Screens, input validation for usability, display itineraries and checklists, cache a downloaded trip, send Bearer token | Connect directly to database, contain database/service secrets, decide permit applicability, call Gemini directly |
| FastAPI API | Authenticate, authorize each trip operation, return destination facts, coordinate generation, validate requests/responses, expose offline-pack endpoint | Trust a client-supplied owner ID; accept unvalidated AI output as a trip |
| Auth service | Register/login, hash and verify passwords, issue and verify short-lived access tokens | Store plaintext passwords or put secrets/sensitive personal data in JWT claims |
| Planner service | Load a destination record, form a bounded prompt, call one LLM adapter, parse and validate itinerary output | Generate permits, emergency numbers, official URLs, or claim estimates are verified facts |
| Rules service | Build permit checklist from curated rules and packing checklist from deterministic rules | Ask the LLM to decide required safety/permit items |
| Postgres | Store app accounts, destination reference data, trip records, days, and checklist state | Be accessed from the mobile client with an administrative key |
| SQLite on device | Store an explicit downloaded snapshot for read-only offline use | Become a second source of truth or silently overwrite server data |

## 4. Request and data flows

### Sign in

1. The app submits email and password to `POST /auth/register` or `POST /auth/login` over HTTPS.
2. FastAPI stores a password hash on registration, or verifies the hash on login.
3. Login returns `{ "access_token": "...", "token_type": "bearer" }`.
4. The app stores the token in EncryptedSharedPreferences (Android Keystore) and includes `Authorization: Bearer <token>` on protected calls.
5. FastAPI validates signature and expiry, reads the user UUID from the token subject, and uses that identity for authorization.

For a student build, use an established password-hashing library with Argon2id and a random server-side signing secret. Start with a short-lived access token and re-login on expiry; add refresh/revocation flows only if time permits. JWT claims are signed, not encrypted, so include only identifiers and token metadata. Never store the signing secret or database credentials in the app.

### Generate a trip

1. The app submits one destination, dates, budget, group type, pace, and interests to `POST /trips/generate`.
2. FastAPI authenticates the user and validates the trip bounds.
3. Planner loads destination facts and any applicable permit record from Postgres.
4. Planner sends the model only the destination facts and user preferences it needs. It requests itinerary JSON matching the API schema.
5. FastAPI validates the response with Pydantic. On invalid output, it may retry once; after that, return a clear error.
6. The rules service attaches permit/document items from curated data and packing items from deterministic rules.
7. FastAPI saves the trip, its day records, and checklist items under the authenticated user, then returns the saved trip.

### Edit and save

The app sends changes to the trip/day endpoint. FastAPI checks ownership before updating. Checklist checkboxes are saved in Postgres while online. There is no collaborative editing in this scope.

### Download and reopen offline

1. User taps Download for offline.
2. The app requests `GET /trips/{trip_id}/offline-pack`.
3. FastAPI checks trip ownership and returns the itinerary, checklist items, and the small destination summary needed by the trip screen.
4. The app stores the response in a local SQLite snapshot and marks it downloaded.
5. When offline, the app opens that snapshot read-only and displays an Offline banner. Re-downloading while online replaces the snapshot.

## 5. API surface

All routes except health and public destination reads are authenticated. The common prefix is `/api/v1`.

| Method and path | Auth | Purpose |
|---|---|---|
| `GET /api/v1/health` | No | Health check |
| `POST /api/v1/auth/register` | No | Create account from email/password |
| `POST /api/v1/auth/login` | No | Verify credentials and issue access token |
| `GET /api/v1/destinations` | No | List supported seed destinations |
| `GET /api/v1/destinations/{destination_id}` | No | Guide, permit summary, and public culture cards |
| `POST /api/v1/trips/generate` | Yes | Generate and save a trip |
| `GET /api/v1/trips` | Yes | List the current user's trips |
| `GET /api/v1/trips/{trip_id}` | Yes | Read one saved trip |
| `PUT /api/v1/trips/{trip_id}/days/{day_no}` | Yes | Save edited activities for one day |
| `PATCH /api/v1/trips/{trip_id}/checklist/{item_id}` | Yes | Update a checklist item's checked state |
| `GET /api/v1/trips/{trip_id}/offline-pack` | Yes | Return the owned trip and checklist as a compact snapshot |

Errors use one response shape, for example `{ "error": { "code": "not_found", "message": "Trip not found" } }`. Use 400 for invalid input, 401 for missing/invalid credentials, 404 for absent or non-owned records, and 429 for rate limits. Returning 404 for a non-owned trip avoids confirming another user's trip ID exists.

## 6. Data model

Use relational tables for ownership and checklists. Keep itinerary activities as JSONB within a day for the small MVP, after schema validation; this makes each day easy to save as a unit.

| Table | Important fields | Notes |
|---|---|---|
| `users` | `id UUID`, `email_normalized UNIQUE`, `password_hash`, `created_at` | App-owned accounts; no Supabase Auth user reference |
| `destinations` | `id`, `name`, `state`, `district`, `latitude`, `longitude`, `altitude_m`, `overview`, `how_to_reach`, `best_months`, `monsoon_months`, `road_access_note`, `network_note`, `status` | 3–5 reviewed seed rows; use nullable/unknown for unavailable facts |
| `destination_fact_sources` | `id`, `destination_id`, `field_key`, `source_id`, `verified_at`, `review_status`, `verified_by`, `notes` | Links each sourced destination field (e.g. altitude or access note) to its evidence; allows multiple/conflicting sources to be recorded |
| `permit_rules` | `id`, `destination_id`, `traveller_category`, `requirement_status`, `permit_name`, `documents_summary`, `steps_summary`, `fee_note`, `official_url`, `effective_from`, `verified_at`, `review_status`, `source_id` | Rules can depend on area and traveller category. Status is required / conditional / not_required / unknown. |
| `culture_cards` | `id`, `destination_id`, `kind`, `title`, `body`, `source_id`, `review_status`, `reviewed_at` | Only public, visitor-relevant summaries; no sensitive/private knowledge |
| `sources` | `id`, `publisher`, `title`, `url`, `source_type`, `retrieved_at`, `license_note`, `permission_note` | Central provenance ledger for factual content |
| `trips` | `id`, `user_id`, `destination_id`, `start_date`, `end_date`, `budget_inr`, `group_type`, `pace`, `interests`, `summary`, `estimated_budget_inr`, `warnings`, `created_at`, `updated_at` | Every query is scoped to authenticated `user_id` |
| `trip_days` | `id`, `trip_id`, `day_no`, `date`, `base`, `travel_note`, `activities JSONB` | Validate activities before writes and after AI output |
| `checklist_items` | `id`, `trip_id`, `kind`, `category`, `label`, `reason`, `checked`, `source_kind` | `kind`: packing / permit / document; `source_kind`: rule / curated / user |

`permit_rules.requirement_status = not_required` is only allowed when a source supports that conclusion for the exact traveller category and area. Conflicting evidence stays `unknown` or `needs_confirmation` until resolved.

## 7. Security and privacy

- Use HTTPS outside local development.
- Hash passwords with a standard adaptive password hashing library; never log passwords or tokens.
- Keep JWT signing secret, database credentials, and AI key in backend environment secrets.
- Keep tokens in EncryptedSharedPreferences. Send tokens only in the Authorization header.
- Validate JWT signature, expiry, issuer/audience if configured, and accepted algorithm. Use the authenticated UUID from `sub`; do not accept an owner ID from request JSON.
- Every trip and checklist query must constrain by both record ID and authenticated user ID.
- The server is the only database client. If a privileged Supabase/service role is used, it may bypass RLS; enforce ownership checks in FastAPI and never expose that credential to the mobile app. Custom JWTs are not automatically Supabase Auth identities.
- Store only the account data needed for saved trips. The scoped MVP does not collect passport/Aadhaar documents, continuous location, or emergency contacts.
- Avoid returning whether a different user's trip ID exists. Apply basic login/generation rate limits.

## 8. AI boundary and failure behavior

- The planner calls the model only from the backend through one adapter module.
- Send a bounded request with one destination, dates, group preferences, and a concise set of curated facts.
- Require JSON with fields validated by Pydantic: itinerary summary, estimated budget, days, activities, and warnings.
- Permit rules and packing items are assembled from database/rule records after generation; the model cannot author those facts.
- Treat activity cost and travel time as estimates and label them in the UI.
- If the model is unavailable or returns invalid data after one retry, show a retryable error. Keep already saved trips and offline packs available.
- Cache identical generation requests for a short, documented period only if it does not return a trip owned by another user. Apply a per-user rate limit.

## 9. Offline design

The offline feature is a read-only saved snapshot, not a background sync system.

- Local store: SQLite tables for downloaded trip metadata, days/activities, and checklist items.
- Download: replace the existing snapshot for that trip after a successful server response.
- Offline open: read only from the local snapshot, show an Offline indicator, and explain if no snapshot exists.
- Offline edits: disabled in this version; the UI must not imply a change was saved remotely.
- Omit offline maps and image downloads. The current trip and checklist should remain small enough for SQLite.

## 10. Data procurement and maintenance

There is no single authoritative all-India source/API for every permit rule, remote road condition, ATM/fuel point, hospital status, and mobile-coverage condition. For this scope, curate 3–5 destinations manually, maintain source provenance, and show uncertainty. The sources below are starting points; verify the specific destination and intended use before loading data.

| Data | Source to start with | Collection and display rule |
|---|---|---|
| Destination overview, season, access | Ministry/state tourism, district administration, park/forest/site authority | Write a short original summary; retain the URL and source date. Check reuse terms before copying text or images. |
| ILP/PAP/entry rules | Responsible state/UT permit portal and current notification/gazette; MHA for central PAP/RAP restrictions | Record traveller category, exact area, steps, documents, official link, effective/verified dates. Resolve conflicts with the issuing authority; otherwise show “needs confirmation.” See [MHA PAP/RAP FAQ](https://www.mha.gov.in/sites/default/files/FAQs-onPAPandRAP.pdf), [Arunachal eILP](https://eilp.arunachal.gov.in/), [Nagaland ILP portal](https://ilp.nagaland.gov.in/), and [Lakshadweep entry permit](https://lakshadweep.gov.in/tourism/entry-permit/). |
| Emergency number | Ministry of Home Affairs ERSS | Store 112 as the national fallback; local contacts need a separate official source and fresh confirmation. [MHA ERSS-112](https://www.mha.gov.in/emergency-response-support-system-erss) |
| Nearby hospitals | [data.gov.in National Hospital Directory](https://data.gov.in/catalog/hospital-directory-national-health-portal), district health/hospital pages, direct facility confirmation | Verify that a facility is open, contact details work, and emergency capability is appropriate; a directory listing alone does not guarantee this. Record checked date. |
| ATM, fuel, roads, coordinates | Government/district/operator sources; OpenStreetMap (OSM) can help find candidate POIs | Verify important entries locally or with the operator. Attribute OSM and comply with ODbL. Do not treat missing OSM data as proof a service is absent. [OSM license and attribution](https://www.openstreetmap.org/copyright) |
| Altitude | Official destination source where possible; otherwise a named-point elevation/DEM as an approximate cross-check | Record coordinate, source/resolution, and that the value is approximate; independently verify values used to trigger safety warnings. NASA SRTM is an elevation dataset, not an official settlement-altitude directory. [NASA SRTM](https://data.nasa.gov/dataset/nasa-shuttle-radar-topography-mission-global-1-arc-second-v003-e47e1) |
| Network quality | Operator coverage maps and TRAI's indicative network maps; optional consent-based field notes | Record operator, place/route, review date, and uncertainty. Never promise connectivity based on a coverage map. [TRAI network maps](https://anubhav.trai.gov.in/citizen/my-speed/network-map) |
| Culture cards | Tourism and heritage authorities for public facts; community-authored material and local reviewer for etiquette | Paraphrase, cite, and seek community review. Exclude private/sacred/restricted knowledge without permission. Respect asset-specific copyright and reuse terms. [Incredible India terms](https://www.incredibleindia.gov.in/en/terms-of-use), [UNESCO ethical principles](https://ich.unesco.org/en/sustainable-development-and-ich-00866) |

### Suggested collection workflow

1. Choose the 3–5 destinations and exact user case (initially, domestic travellers) before researching permits.
2. Create a research spreadsheet with one fact per row: destination, field, value, units/category, source title/URL, source publication/effective date, retrieved date, reviewer, confidence/status, and notes.
3. Use the responsible authority's source for permits. Cross-check every “required” and “not required” claim against another official source or direct confirmation. The sources reviewed show that rules vary by traveller category and area; one state-level yes/no flag is insufficient.
4. Verify emergency contacts, hospitals, road notes, ATM/fuel points, and network notes separately. Set volatile facts to unknown when not verified.
5. Write culture cards in original wording, check source reuse rights, and get a local reviewer for cultural guidance where possible. Do not scrape entire sites or repackage photos/maps without a suitable license.
6. Have a second teammate review all permit, emergency, and safety-triggering values. Load approved records from a simple CSV/SQL seed file into Postgres.
7. Show a source link and last-verified date beside permit guidance. Recheck permit/emergency facts before every demo; a quarterly review is a reasonable student-team suggestion, not an official government update interval.

### Research limitations to reflect in the app

- Government permit pages can conflict or lag. Research found disagreement between Nagaland government pages about foreign-tourist ILP requirements; do not ship a definitive claim for that case without confirmation.
- No common permit API or universal refresh schedule was identified.
- OSM and government directories can be incomplete or stale for remote facilities.
- Network coverage maps are indicative, not guarantees.
- Public availability does not automatically grant reuse rights for text, images, maps, or community knowledge.
- Weather is not part of the six-feature core. If added later, Open-Meteo's standard forecast defaults to 7 days and supports up to 16, so use seasonal guidance for trips outside the forecast horizon; follow its attribution/license terms. [Forecast API](https://open-meteo.com/en/docs), [license](https://open-meteo.com/en/license)

## 11. Seed and deployment layout

Suggested repository organization:

```text
app/
  src/main/java/com/yatri/app/
    screens/            # activities: tabs, destination, planner, trip, day edit, offline
    api/                # authenticated FastAPI client (HttpURLConnection + org.json)
    auth/               # session state and encrypted token store
    offline/            # SQLite snapshot repository
    model/              # API response/request models
    logic/              # validators and formatting (plain Java, unit-tested)
    ui/                 # view factory, shared page states, trip renderer
  src/test/java/        # JVM unit tests
backend/
  app/routers/           # auth, destinations, trips, checklist
  app/services/          # auth, planner, packing, permits
  app/schemas/           # Pydantic request/response schemas
  app/db/                # Postgres queries and ownership-scoped access
  seed/                  # destinations, permits, sources, culture cards
```

Keep app, database, and AI secrets in their appropriate runtime: the mobile app receives only public API configuration; backend-only secrets stay with FastAPI. Use separate development and demo database configuration, and keep the seed-data spreadsheet/source ledger with the team rather than embedding credentials or private applicant data.

## 12. Acceptance walkthrough

The demo is ready when a real Android device can:

1. Register or sign in and receive a Bearer token.
2. Browse one of the 3–5 seeded destinations and see its sourced permit guidance.
3. Generate a short itinerary; invalid AI output produces an error instead of a broken trip.
4. See the rule-based packing and permit/document checklists.
5. Edit an activity and retrieve the saved trip again.
6. Download the trip, enable airplane mode, and reopen the read-only snapshot with an Offline indicator.

All deferred items in `scoped-down-features.md` remain future scope until this walkthrough works end to end.
