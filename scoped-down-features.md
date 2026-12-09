# Yatri: Scoped-Down Mini-Project Features

This is a reduced, implementable feature set for a mini-project demo. It keeps Yatri's main promise—help a traveller plan and prepare for an offbeat trip—while limiting data research, integrations, and offline behavior.

## First priority: 6 core features (P0)

All six feature groups below are the first-priority implementation scope for the mini project. Complete this scope before starting any deferred feature. The ordering in the table is the suggested implementation sequence, not a change in priority: every row is P0 for this project.

| Order | Priority | Core feature | Based on PDF feature(s) | Scope for the mini project |
|---:|---|---|---|---|
| 1 | P0 | Email/password account and saved trips | F1, part of F3 | Register and log in through FastAPI; backend issues a Bearer token; users can create and retrieve their own trips. Guest browsing can remain read-only. No Google sign-in. |
| 2 | P0 | Destination guide with permit checklist | F4 + F6 | Support 3–5 researched destinations. Show overview, best months, how to reach, applicable permit, required documents, official link, and last-verified date. |
| 3 | P0 | Rule-based packing checklist | F5 | Generate items from trip length, season, altitude, connectivity, and selected activities. Users can tick items and add their own. AI does not decide required items. |
| 4 | P0 | AI trip planner | F2 | One destination per trip; short trips; fixed form and validated itinerary JSON. Use curated destination facts as prompt context. |
| 5 | P0 | Editable itinerary | F3 | View day cards, edit/add/remove activities, and save. Skip complicated drag-and-drop and multiple regeneration controls if time is tight. |
| 6 | P0 | Offline trip pack | F7, narrowed | Download and reopen the saved itinerary and checklists without a network. Keep it read-only initially; no map tiles, image downloads, or offline-sync conflict handling. |

These are six **feature groups**, not necessarily six individual API endpoints or screens. Combining F4 and F6 makes the destination guide useful as one coherent capability. Including a limited offline pack preserves an important differentiator.

## Data boundary

Seed **3–5 destinations**, not the proposal's 20–25, and keep a source and `last_verified` date for every fact that can change. For each destination, collect only:

- Name, state/district, coordinates, altitude, short overview, and how to reach.
- Best months and monsoon months; basic road/access notes.
- Permit type and applicable traveller group, documents, steps, fee only if verified, official link, source, and last verification date.
- Network quality if known, nearest ATM/fuel, nearest hospital, and emergency contact only if verified.
- A small number of reviewed culture/etiquette cards, each with a source.

Keep unknown values explicit as “unknown” or “verify locally”; do not turn missing research into “no permit” or “no risk.”

## Deliberately deferred from the demo

| PDF feature(s) | Deferred scope | Reason |
|---|---|---|
| F8 | SOS and share-trip links | Device messaging, location permissions, privacy, and link access add testing and security work. |
| F9 | AI chat assistant | A second AI feature is not needed to demonstrate trip planning. |
| F10 | Live weather and alerts | Adds an external service; forecasts only cover a limited upcoming window, not arbitrary future trip dates. |
| F11 | Spend tracking and group splitting | The trip budget can stay as a planning input; spending records are a separate workflow. |
| F12 | Standalone phrasebook | A few useful phrases can live in culture cards; a full phrasebook can come later. |
| F13 | Local stays and guide listings | Requires accurate, maintained business contact and price data. |
| F14 | Map screen and offline map tiles | Adds map SDK setup, route presentation, and tile/offline considerations. |
| F7 extras | Images, map tiles, offline editing and sync | Keep the first offline version to downloaded trip data and checklists. |

Bookings/payments, reviews, and live government road-status feeds remain out of scope, as in the original proposal.

## Cross-cutting implementation rules

- Permit, emergency, season, and culture facts come from curated data, not AI memory.
- Label AI travel times and costs as estimates; don't present them as verified facts.
- The backend checks that a trip belongs to the authenticated user on every read and write.
- Keep passwords hashed in the backend and signing secrets out of the mobile app.
- Make the core trip flow work with loading, empty, and error states.
- Demonstrate on a real Android phone, including downloading a trip and reopening it offline.

## Suggested demo path

1. Browse a supported destination.
2. Create an account or sign in.
3. Enter dates, budget, group type, pace, and interests.
4. Generate and review the itinerary.
5. Check the destination's permit requirements and packing list.
6. Edit one activity, save the trip, download it, enable airplane mode, and reopen it.

## Authentication choice for this scope

Use a small first-party email/password flow if implementing authentication is part of the learning objective:

- `POST /auth/register` stores an email and password hash.
- `POST /auth/login` checks the password and returns a signed access token.
- Protected requests send `Authorization: Bearer <token>`.
- FastAPI verifies the token and derives the user ID from its subject claim; it never trusts a user ID supplied by the app for authorization.

Supabase Postgres can still be used as the database without using Supabase Auth. If the backend uses a privileged database key, enforce per-user ownership checks in FastAPI; don't assume database row policies automatically apply to custom tokens.

## Completion target

The mini project is complete when one supported user can sign in, plan a trip to one of the seeded destinations, see a valid editable itinerary, review permit and packing checklists, save the trip, and reopen it offline on a real device. Deferred features should be presented as future scope, not as partially implemented demo promises.
