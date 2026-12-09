# Yatri: AI Trip Planner for Remote and Offbeat Travel

**Source PDF date:** December 9, 2026  
**Length:** 25 pages  
**Name status:** Yatri is a working name.

This Markdown follows the PDF's order and captures its prose, tables, implementation details, and the text in its two diagrams. Page references refer to the source PDF.

## Overview and problem (PDF pages 1–2)

Yatri is a proposed Android/iOS app that turns a request such as “5 days somewhere offbeat in the hills in April” into a day-by-day plan, permit checklist, terrain- and season-specific packing list, and culture guide. The trip can all be used offline once downloaded.

**One-line pitch:** an AI trip planner for remote and offbeat places anywhere in India, where generic travel apps stop working: mountains, forests, islands, deserts, and small villages.

### Problem

- Generic planners such as Google Travel, MakeMyTrip, and TripAdvisor focus on cities and hotels. They provide little information about Inner Line Permits (ILPs), road closures, landslide seasons, or the last ATM before a 200 km stretch.
- Information about remote and offbeat places is scattered across state tourism sites, blogs, and Reddit threads, and much of it is out of date.
- Mobile network coverage is patchy in remote areas, so an app that requires internet fails where it is needed.
- Visitors may not know local customs, such as monastery dress codes, photography rules, asking before entering a village, or tribal-specific etiquette. This can cause friction with communities.

### Solution

1. **AI trip planner:** The user enters destination, dates, budget, group type, and interests. The AI returns an editable structured itinerary.
2. **Remote-travel kit:** For each destination, provide a permit and document checklist, a packing list generated from altitude, season, and activities, and connectivity/ATM/fuel notes.
3. **Culture guide:** Short cards about local communities, festivals, food, etiquette dos and don’ts, and useful phrases.
4. **Offline pack:** Save the whole trip— itinerary, checklists, culture cards, emergency numbers, and map tiles—on the phone.
5. **Safety layer:** District-specific emergency contacts, share-my-trip for family, and an SOS that works over SMS without data.

### Comparison with generic travel apps

| Area | Generic travel apps | Yatri |
|---|---|---|
| Focus | Cities, hotels, flights | Remote and offbeat places across India |
| Permits (ILP/PAP) | Not covered | Checklist per region, with official links |
| Packing | Generic or none | Generated from altitude, weather, and activities |
| Culture and etiquette | Rare | A card set per destination |
| Offline | Partial | Whole trip offline by design |
| Planning | Search and book | AI plan the user can edit, with reasons |

## SDG alignment and target users (PDF pages 2–4)

Yatri maps first to **SDG 8, Target 8.9 (sustainable tourism)**, with secondary links to SDGs 11, 12, and 3. The rubric allocates 10 marks to this area, so each SDG claim is tied to a feature.

| SDG | Target | Feature that delivers it | How impact is shown in the demo |
|---|---|---|---|
| **8: Decent work and economic growth** | **8.9:** by 2030, promote sustainable tourism that creates jobs and promotes local culture and products (UN metadata) | Plans favour homestays, local guides, local food, and craft markets; “Support local” tags appear on suggestions | Count of local businesses suggested per itinerary |
| **12: Responsible consumption and production** | **12.b:** tools to monitor the impact of sustainable tourism that creates jobs and promotes local culture | Destination eco tips (plastic-ban zones, carry-back-your-waste), a responsible-traveller pledge, and a trip-footprint summary | “Responsible score” on a finished trip |
| **11: Sustainable cities and communities** | **11.4:** protect and safeguard the world’s cultural and natural heritage | Culture cards, etiquette rules, heritage-site information, photography rules, and sacred-site rules | Culture-card views before arrival |
| **3: Good health and well-being** | **3.6 / 3.d:** road safety and managing health risks | Altitude-sickness warnings, road-condition notes, emergency numbers, and offline SOS | Safety checklist completed before travel |

The problem statement for the presentation slide is: travellers to remote and offbeat places in India lack one reliable source for permits, safety, packing, and cultural norms. This can lead to unsafe trips, friction with local communities, and tourism income bypassing local people.

**Real-world impact line:** routing visitors to local homestays and guides keeps tourism income in remote communities (8.9). Etiquette guidance reduces cultural friction and protects heritage (11.4).

The main target user is a domestic traveller aged **20–35**, from a metro city, planning a first trip to a remote or offbeat place.

| Persona | Who | Needs | Key features |
|---|---|---|---|
| Riya, solo backpacker | 23, Bengaluru; first solo trip to the mountains | Safety, budget plan, what to pack, permit steps | AI plan, permit checklist, share-my-trip, SOS |
| Arjun’s group, college friends | 4 people; road trip to a high-altitude region | Day-wise route, fuel/ATM stops, altitude preparation, split budget | Itinerary, route notes, packing list, offline pack |
| The Mehtas, family | Parents and 2 kids; a hill station and wildlife park | Comfortable pace, health, kid-friendly stays | Pace setting, season and altitude warnings, emergency contacts |
| Hannah, foreign tourist | Visiting India; wants islands and mountain villages | Protected Area Permit rules, culture, phrases | Permit information, culture cards, phrasebook |

## Features and remote-travel content (PDF pages 4–8)

The MVP has six **P0** features. The document says to build those end to end before any P1 work because the rubric marks “all planned features implemented.”

| ID | Feature | What it does | Priority |
|---|---|---|---|
| F1 | Sign up / log in | Email and Google sign-in (Firebase Auth); guest mode for browsing | P0 |
| F2 | Trip planner (AI) | Form for destination, start/end dates, budget (INR), group type, pace, and interests. AI returns a day-by-day itinerary as JSON, shown as day cards. | P0 |
| F3 | Edit itinerary | Reorder, delete, or add activities; “regenerate this day” button; save trip | P0 |
| F4 | Destination guide | Per-destination page with overview, best season, how to reach, permits, connectivity, ATMs/fuel, and culture cards | P0 |
| F5 | Smart packing list | Generated from altitude, season, weather forecast, activities, and trip length; tick-off checklist; add own items | P0 |
| F6 | Permit and document checklist | Permit needed (ILP / PAP / none) by state and nationality, documents, fee, official link, tick-off | P0 |
| F7 | Offline trip pack | Download itinerary, checklists, culture cards, and emergency numbers to local storage | P1 |
| F8 | Safety: SOS + share trip | SOS sends SMS with last GPS location to emergency contacts; share a read-only trip link | P1 |
| F9 | AI chat assistant | “Ask Yatri”: trip-context answers to questions such as “Is Ziro OK in July?” | P1 |
| F10 | Weather + alerts | 7-day forecast per stop; warning banner for heavy rain / landslide season | P1 |
| F11 | Budget tracker | Planned vs. spent per category, split among group members | P2 |
| F12 | Phrasebook | 20–30 common phrases in each region’s local language, with transliteration | P2 |
| F13 | Local stays and guides | Curated seed list of homestays/guides with a “support local” tag | P2 |
| F14 | Map view | Itinerary stops on a map with route lines; offline tiles later | P2 |

**Out of scope for now:** bookings and payments, user reviews, and real-time road status from government feeds.

### Remote-travel module and permits

Permit, safety, and culture facts come from Yatri’s curated database, never from the AI’s memory. The AI builds plans around those facts. Since permit rules change, every database row stores a `last_verified` date and an official-source link, and the app displays both.

The PDF labels the following as **seed data; verify before demo**. It says many remote parts of India require entry permits, with rules varying by region and nationality. It gives these examples:

- Non-resident Indian citizens need an ILP for Arunachal Pradesh, Nagaland, Mizoram, and Manipur. The cited source is [Happyfares, October 2026](https://www.happyfares.in/blog/inner-line-permit-northeast-flying-arunachal-mizoram-nagaland-manipur-2026/).
- Lakshadweep requires approval from its administration.
- Foreigners need a Protected Area Permit (PAP) for protected areas in states including Himachal Pradesh, Jammu & Kashmir, Uttarakhand, Rajasthan, Sikkim, and the Andaman & Nicobar Islands. The cited source is [Air India](https://www.airindia.com/in/en/travel-information/visa-documents/travel-to-india.html).
- The app is intended to cover every region type below, not just one area.

| Region type | Examples | Permit and entry notes | What the app stores |
|---|---|---|---|
| Mountains and high altitude | Himalayan valleys, high passes, treks | Some protected or border areas need permits; foreigners need a PAP in several states | Altitude, permit rules per area, road-open months, altitude-sickness warnings |
| Inner Line Permit states | Arunachal Pradesh, Nagaland, Mizoram, Manipur | ILP for Indians from other states, applied for on each state’s online portal | Official portal link, fee, documents |
| Islands | Andaman & Nicobar, Lakshadweep | Lakshadweep needs administration approval; some Andaman areas are restricted | Permit steps, ferry notes, network |
| Forests and wildlife | National parks, tiger reserves | Safari bookings; many parks close in monsoon | Open months, official booking link |
| Deserts and border areas | Rajasthan and Gujarat border regions | Some border zones may need a permit | Permit notes, heat-season warnings |
| Rural and offbeat villages | Western Ghats, coastal and tribal villages | Usually no permit; respect community rules and fees | Etiquette, homestays, nearest ATM and hospital |

The seed data is to cover **20–25 destinations**, spread across these region types, each with its official source and `last_verified` date.

**Permit-card rule:** if any stop on a trip needs a permit, the permit card appears at the top of the trip with a red **“Required before you travel”** badge. It stays red until the user ticks it.

### Packing-list engine

The packing list is rule-based, rather than being generated by AI alone, to make it predictable and easy to explain in a viva. AI may add at most five extras, each with a reason.

| Input | Condition | Items added |
|---|---|---|
| Always | Every trip | ID (originals and photocopies), permit printouts, power bank, cash (remote ATMs are rare), basic medicines, reusable water bottle |
| Altitude | Any stop above 2,500 m | Heavy jacket, thermals, gloves, woollen cap, lip balm, sunscreen, altitude-sickness note (“consult a doctor”) |
| Season | Monsoon months for that region | Rain jacket, waterproof bag covers, quick-dry clothes, leech socks, extra-day buffer |
| Winter | Minimum temperature below 5 °C | Layers, thermal flask, warm socks |
| Activity | Trekking | Trekking shoes, trekking pole, headlamp, first-aid kit |
| Activity | Monastery / religious sites | Modest clothes covering shoulders and knees |
| Connectivity | Stop marked low/no network | Downloaded offline maps, printed itinerary, emergency numbers written down |
| Trip length | Over 7 days | Laundry kit, extra power bank |

### Culture guide and destination essentials

Each destination has **4–6 culture cards**, written by the team from official tourism sites and checked against a second source.

- **Communities:** a respectful paragraph about who lives there—for example, Buddhist communities in Ladakh, the Toda in the Nilgiris, and Bishnoi villages in Rajasthan.
- **Etiquette dos and don’ts:** ask before photographing people; remove shoes at monasteries and walk clockwise; ask permission before entering a village or private land; do not touch sacred objects; respect community-run village rules and fees.
- **Festivals:** name, month, and what happens—for example Losar, Onam, and the Pushkar fair.
- **Food:** signature dishes and a vegetarian or dietary note where relevant.
- **Phrases:** hello, thank you, how much, and help (P2 phrasebook).

For every destination, store mobile network quality (good / patchy / none, by operator if known), nearest ATM and fuel, nearest hospital, police and district emergency number, typical road condition, and landslide season. The PDF identifies these as information generic travel apps lack and a highlight of the demo.

## AI design (PDF pages 8–10)

The AI is called only from the backend, never directly from the app. It must return JSON matching a fixed schema, and the backend validates that JSON before the app receives it. This keeps the API key off the phone, makes output predictable, and allows verified facts to be injected.

### Model choice

- **Default:** Google Gemini Flash-tier model through the Gemini API. The PDF notes a free tier and JSON output with a response schema, and says to check the current model name in Google AI Studio when starting.
- **Fallback:** keep AI calls behind one `llm.py` service so switching to another provider (OpenAI, Groq) is a one-file change.

### Plan-generation sequence

1. The app sends the trip form to `POST /trips/generate`.
2. The backend loads verified facts for each destination from the database: permits, season notes, network, altitude, culture highlights, and local stays.
3. The backend builds the prompt from system rules, the user’s form, and those facts.
4. Gemini returns JSON. The backend validates it with a Pydantic model. If validation fails, it retries once with the error message, then returns a friendly error.
5. The backend runs the rule-based packing engine and attaches the permit checklist. Both come from the database, not the AI.
6. The trip is saved and returned to the app.

### Prompt template (system part)

> You are Yatri, a travel planner for remote and offbeat places in India.  
> Use ONLY the destination facts provided below for permits, safety, and connectivity.  
> If a fact is not provided, say “verify locally” instead of guessing.  
> Plan realistic travel times on mountain roads (assume 25–35 km/h average).  
> Prefer local homestays, local guides, and local food; tag them `support_local=true`.  
> Keep at least one buffer half-day per 5 days in monsoon or high-altitude trips.  
> Add acclimatisation (no ascent jump over ~1,000 m sleeping altitude in a day above 3,000 m).  
> Respect local customs; add an etiquette tip when a stop is a religious or village site.  
> Return JSON matching the schema exactly. No text outside JSON.

The user part carries the form values and a `FACTS:` block with database rows for each destination.

### Simplified output schema (Pydantic)

```python
class Activity(BaseModel):
    time: str  # "08:00"
    title: str  # "Visit the old monastery"
    place: str
    duration_min: int
    cost_inr: int | None
    support_local: bool = False
    tip: str | None  # etiquette or safety tip

class Day(BaseModel):
    day: int
    date: str  # ISO date
    base: str  # where you sleep
    travel_note: str | None  # "6 h mountain drive, start early"
    activities: list[Activity]

class Itinerary(BaseModel):
    summary: str
    est_budget_inr: int
    days: list[Day]
    warnings: list[str]  # weather, altitude, road
```

### Other AI uses

| Use | Endpoint | Input | Output |
|---|---|---|---|
| Regenerate one day | `POST /trips/{id}/days/{n}/regenerate` | Trip + day + optional user note (e.g. “more relaxed”) | One Day |
| Ask Yatri chat (P1) | `POST /chat` | Question + trip summary + destination facts | Short answer, with “verify locally” when facts are missing |
| Packing extras | Inside generate | Activities + season | Up to 5 extra items with reasons |

### Guardrails

- Permits, emergency numbers, and official links always come from the database and are never generated.
- Hard cap: trips of **1–15 days** and **1–5 destinations**, to keep prompts small.
- Cache: the same form returns its cached plan for **24 hours** to save quota.
- Rate limit: **10 generations per user per day**.
- Every AI screen shows: **“AI suggestions: confirm timings and permits before travel.”**

## Screens, flows, and design system (PDF pages 11–13)

The app has **12 screens** behind a four-tab bottom bar: Home, Trips, Explore, Profile. UI design is worth 20 of 50 marks; all screens share one design system.

| ID | Screen | Tab | Main elements |
|---|---|---|---|
| S1 | Splash + onboarding (3 slides) | n/a | “Plan with AI, travel prepared, respect local culture”; Get started |
| S2 | Login / sign up | n/a | Email, Google, continue as guest |
| S3 | Home | Home | Greeting, “Plan a new trip” card, upcoming-trip card, featured offbeat-destinations carousel |
| S4 | Plan trip form (3 steps) | Home | Step 1: where + when; Step 2: budget, group, pace; Step 3: interests chips (nature, culture, trekking, food, festivals, photography) |
| S5 | Generating | Home | Loading animation with tips, e.g. “Tip: carry cash, ATMs are rare in remote areas” |
| S6 | Trip overview | Trips | Header image, dates, budget; alert cards (permit required, monsoon); tabs: Itinerary / Packing / Permits / Culture |
| S7 | Day detail | Trips | Timeline of activities, travel note, “regenerate day”, edit, map button |
| S8 | Packing list | Trips | Grouped checklist (documents, clothing, health, gear), progress bar, add item |
| S9 | Permits and documents | Trips | Permit card per state, docs list, fee, “Apply on official site” button, tick-off |
| S10 | Explore / destination | Explore | Search; state filter; destination guide with overview, season, how to reach, network, ATMs, culture cards |
| S11 | Safety / SOS | Profile + floating on trip | Emergency contacts, SOS button, share trip, district helplines |
| S12 | Profile and settings | Profile | Saved trips, offline downloads, emergency contacts, language, log out |

### Main flow: plan a trip

1. Home → tap “Plan a new trip”.
2. Fill the three-step form → Generate.
3. Generating screen (5–15 seconds) → Trip overview.
4. If any stop needs a permit, a red permit alert appears → open Permits tab → Apply on official site → tick off.
5. Check Itinerary → edit or regenerate a day.
6. Packing tab → tick items.
7. Save + Download for offline.

### Other flows

- **Explore first:** Explore → destination page → “Plan a trip here” (form pre-filled).
- **No network while on the trip:** open the app → offline trip loads from local storage → SOS sends an SMS with the last known location.

### Design system

- **Colours:** primary forest green `#1F6F50`; accent sunrise orange `#F28C28`; alert red `#D64545`; background `#F7F7F5`; text `#1C1C1C`.
- **Type:** one font family (Inter or Poppins): 24 px titles, 18 px section heads, 14–16 px body.
- **Components:** card (12 px radius, soft shadow), primary/secondary buttons, chip, checklist row, alert banner, day timeline item, bottom tab bar.
- **Rules:** 8 px spacing grid; minimum 44 px touch targets; dark mode optional; every list has an empty state and every network call has loading and error states.
- Make the UI in Figma first (Review 1), then build from the same components so the app matches the mockups.

## Architecture and technology (PDF pages 13–16)

Yatri has three layers: the mobile app, a FastAPI backend, and data plus external services. The app never calls the AI or database for trip data directly. Login is the exception: the app signs in through the Supabase Auth SDK and sends the resulting token to the backend.

### Architecture diagram transcription (PDF page 13)

The diagram is captioned **“The app talks only to our backend; the backend talks to AI and data.”** Its three columns and contents are:

| Mobile app (Expo) | Backend (FastAPI) | Data and services |
|---|---|---|
| **API client:** HTTPS + JSON; JWT on each call | **Routers:** REST `/api/v1`; Swagger at `/docs` | **Supabase Postgres:** trips, destinations, culture, checklist |
| **Login:** Supabase Auth SDK; email + Google | **Auth check:** verifies Supabase JWT; rate limit per user | **Supabase Auth:** issues JWT tokens |
| **Screens + navigation:** 12 screens, 4 tabs; Zustand + TanStack | **Planner + rules:** prompt + DB facts; packing, permits | **Gemini API:** itinerary as JSON |
| **Offline + SOS:** expo-sqlite trip pack; expo-sms, location | **Weather proxy:** cached 3 h | **Open-Meteo:** 7-day forecast |

Every app request goes to the backend’s routers. The backend checks the token, loads verified facts from Postgres, asks Gemini for the itinerary, applies packing and permit rules, and returns one validated response.

**Request walk-through (plan a trip):** app form → `POST /api/v1/trips/generate` with JWT → auth check → planner loads destination facts from Postgres → Gemini returns JSON → Pydantic validation → rules engine adds packing and permit items → saved to Postgres → response to app → user can download for offline.

### Recommended technology stack

The recommended stack is React Native (Expo) with TypeScript, a FastAPI backend, and Supabase (Postgres + Auth). It matches the team’s existing React, Python, and SQL knowledge and can run entirely on free tiers. If the lab requires native Android (Kotlin) or Flutter, only the app layer changes; backend and AI design remain the same.

| Layer | Choice | Why | Alternative |
|---|---|---|---|
| Mobile app | React Native + Expo, TypeScript | One codebase for Android and iOS; reuses React skills; Expo Go for quick phone testing | Flutter; Kotlin + Jetpack Compose |
| Navigation | React Navigation (bottom tabs + stack) | Standard, well documented | Expo Router |
| State and data | Zustand (app state) + TanStack Query (server data, caching) | Small, simple, easy to explain | Redux Toolkit |
| UI | Custom components + react-native-paper base | Matches the design system | NativeWind (Tailwind) |
| Offline storage | `expo-sqlite` (trip pack) + AsyncStorage (settings) | Works with no network | MMKV |
| Maps and location | `react-native-maps`, `expo-location` | Itinerary map, SOS location | Mapbox (offline tiles) |
| SMS for SOS | `expo-sms` | Opens SMS app pre-filled; works without data | Native module |
| Backend | FastAPI (Python 3.11+) | Fast to build, auto Swagger docs, Pydantic validation for AI JSON | Node + Express |
| Database | PostgreSQL on Supabase | Relational data (trips, days, destinations), free tier | Firebase Firestore |
| Auth | Supabase Auth (email + Google) | Gives JWTs backend can verify | Firebase Auth |
| AI | Gemini API (Flash-tier model) | Free tier, JSON schema output | OpenAI, Groq |
| Weather | Open-Meteo API | Free, no API key | OpenWeatherMap |
| Images | Supabase Storage / Unsplash links | Destination photos | Cloudinary |
| Backend hosting | Render (free web hosting service) or Railway | Easy deploy from GitHub | Fly.io |
| Dev tools | GitHub, GitHub Actions (lint + test), Figma, Postman, Expo EAS for APK build | Team workflow | n/a |

**Keys and secrets:** `GEMINI_API_KEY`, `SUPABASE_URL`, and `SUPABASE_SERVICE_KEY` live only in the backend `.env` (never committed). The app holds only the Supabase anon key and backend URL.

### Data model

There are **10 Postgres tables** (9 listed below plus one join table). Curated travel facts (states, destinations, permits, culture, stays) are separate from user data (trips, days, checklist items), so curated content can be updated without touching user trips.

| Table | Key columns | Notes |
|---|---|---|
| `users` | `id` (uuid, from Supabase Auth), name, email, home_city, created_at | Profile |
| `emergency_contacts` | `id`, `user_id` → users, name, phone, relation | For SOS |
| `states` | `id`, name, `ilp_required` (bool), `pap_required` (bool), permit_notes, official_url, fee_notes, `last_verified` (date) | One row per state |
| `destinations` | `id`, `state_id` → states, name, lat, lng, altitude_m, `best_months` (int[]), `monsoon_months` (int[]), network (good/patchy/none), nearest_atm, nearest_fuel, nearest_hospital, emergency_phone, road_notes, overview, image_url, `last_verified` | Core curated data; seed 20–25 destinations |
| `culture_cards` | `id`, `destination_id` → destinations, type (community/etiquette/festival/food/phrase), title, body, source_url | 4–6 per destination |
| `local_listings` | `id`, `destination_id`, kind (homestay/guide/eatery/craft), name, contact, price_range, `support_local` (bool) | P2, seed data |
| `trips` | `id`, `user_id` → users, title, start_date, end_date, budget_inr, group_type, pace, interests (text[]), summary, est_budget_inr, warnings (jsonb), status (draft/saved), created_at | One per plan |
| `trip_days` | `id`, `trip_id` → trips, day_no, date, base, travel_note, activities (jsonb) | Activities as jsonb matches the AI schema; simple to edit |
| `checklist_items` | `id`, `trip_id` → trips, kind (packing/permit/document), category, label, reason, checked (bool), source (rule/ai/user) | Packing + permits in one table |
| `trip_destinations` | `trip_id`, `destination_id`, order | Join table linking a trip to its stops |

**Relationships:** a user has many trips; a trip has many days, checklist items, and destinations; a state has many destinations; a destination has many culture cards and listings.

**Security:** enable Row Level Security (RLS) in Supabase so users can only read and write their own trips. Curated tables are read-only for app users.

## API endpoints (PDF pages 17–19)

The REST API is versioned under `/api/v1`. Every route except `/health` and public destination routes needs `Authorization: Bearer <Supabase JWT>`. FastAPI generates Swagger docs at `/docs`, which the team should show in the viva.

| Method | Path | Purpose | Body / params | Returns |
|---|---|---|---|---|
| GET | `/health` | Uptime check | n/a | `{status: "ok"}` |
| GET | `/states` | All states with permit info | n/a | `State[]` |
| GET | `/destinations` | List / search | `?state_id=&q=` | `Destination[]` (summary) |
| GET | `/destinations/{id}` | Full guide | n/a | Destination + culture cards + listings |
| POST | `/trips/generate` | AI plan | `{destination_ids, start_date, end_date, budget_inr, group_type, pace, interests}` | Trip with days, checklist, warnings |
| GET | `/trips` | My trips | n/a | `Trip[]` (summary) |
| GET | `/trips/{id}` | One trip, full | n/a | Trip + days + checklist + destinations |
| PATCH | `/trips/{id}` | Rename, change status | `{title?, status?}` | Trip |
| DELETE | `/trips/{id}` | Delete trip | n/a | 204 |
| PUT | `/trips/{id}/days/{day_no}` | Save edited day | `{activities}` | Day |
| POST | `/trips/{id}/days/{day_no}/regenerate` | AI redo one day | `{note?}` | Day |
| PATCH | `/checklist/{item_id}` | Tick / untick | `{checked}` | Item |
| POST | `/trips/{id}/checklist` | Add own item | `{kind, category, label}` | Item |
| GET | `/trips/{id}/offline-pack` | Everything for offline in one JSON | n/a | Trip + destinations + culture cards + contacts |
| GET | `/weather` | Forecast for a stop (proxied Open-Meteo, cached 3 h) | `?lat=&lng=` | 7-day forecast |
| POST | `/chat` (P1) | Ask Yatri | `{trip_id?, message}` | `{reply}` |
| GET / POST / DELETE | `/me/contacts` | Emergency contacts | — | `Contact[]` |

All errors use one JSON shape: `{error: {code, message}}`. Use **400** for validation errors, **401** when the token is missing, **404** when not found, **429** when rate limited, and **502** when the AI fails after a retry.

## Offline mode and safety (PDF page 19)

A saved trip must open and work fully without a network connection. Only generating, regenerating, chat, and weather require internet.

### Offline pack sequence

1. User taps “Download for offline” on a trip.
2. App calls `GET /trips/{id}/offline-pack` and writes JSON to `expo-sqlite` tables `offline_trips` and `offline_checklist`.
3. App downloads the trip’s destination images to the file system.
4. On app open, if there is no network (`expo-network`), the app reads from SQLite and displays an “Offline” banner.
5. Checklist ticks made offline enter a `pending_sync` queue and are sent to the API when the network returns (last write wins).

### Safety features

- **SOS button:** a 2-second long press prevents accidental activation. It gets location from `expo-location` (last known location if there is no GPS fix), then opens the SMS app pre-filled to all emergency contacts: “SOS from Yatri. I need help. Location: `https://maps.google.com/?q=lat,lng`. Trip: `<trip name>`, Day 3.” SMS works without mobile data.
- **Call 112:** one-tap call to India’s emergency number, plus the district helpline stored for each destination.
- **Share trip:** create a read-only itinerary link for family (P1).
- **Pre-trip safety checklist:** emergency contacts added, offline pack downloaded, permit ticked, altitude note read.
- **Altitude warnings:** if consecutive stops climb more than about 1,000 m in sleeping altitude above 3,000 m, show a warning and suggest a rest day.
- **Monsoon warnings:** if dates fall in a destination’s `monsoon_months`, show a landslide-risk banner and suggest buffer days.
- **Privacy:** location is read only when SOS is pressed; it is never tracked in the background or stored on the server.

## Repository structure and team plan (PDF pages 20–22)

One GitHub monorepo with `app/`, `backend/`, and `data/` folders is proposed. The modular layout is intended to satisfy the rubric’s “well-defined, modular architecture” criterion.

```text
yatri/
├── app/                              # React Native (Expo, TypeScript)
│   ├── src/
│   │   ├── screens/                  # one folder per screen (Home, PlanTrip, TripOverview, ...)
│   │   ├── components/               # Card, Button, Chip, ChecklistRow, AlertBanner, DayTimeline
│   │   ├── navigation/               # tabs + stacks
│   │   ├── api/                      # client.ts (fetch + auth header), trips.ts, destinations.ts
│   │   ├── store/                    # zustand stores (auth, settings)
│   │   ├── offline/                  # sqlite.ts, sync.ts
│   │   ├── theme/                    # colors.ts, typography.ts, spacing.ts
│   │   └── types/                    # Trip, Day, Activity, Destination (mirror backend schemas)
│   └── app.json
├── backend/                          # FastAPI
│   ├── app/
│   │   ├── main.py                   # app, CORS, routers
│   │   ├── routers/                  # trips.py, destinations.py, checklist.py, weather.py, chat.py
│   │   ├── services/                 # llm.py, planner.py, packing_rules.py, permits.py, weather.py
│   │   ├── schemas/                  # Pydantic models (Itinerary, Day, Activity, TripCreate)
│   │   ├── db/                       # supabase client, queries
│   │   └── auth.py                   # verify Supabase JWT
│   ├── tests/                        # pytest: packing rules, schema validation, routes
│   ├── requirements.txt
│   └── .env.example
├── data/
│   ├── schema.sql                    # create tables + RLS policies
│   └── seed/                         # states.csv, destinations.csv, culture_cards.csv
└── README.md
```

### Conventions

- Branches: `main` (always works) and `feature/<name>`; merge by pull request with one review from a teammate.
- Commit prefixes: `feat:`, `fix:`, `docs:`, `refactor:`.
- TypeScript strict mode; ESLint + Prettier; Python formatted with Black; type hints everywhere.
- Never commit `.env`; keep `.env.example` updated.
- Each person writes a short comment block at the top of the files they own, so everyone can explain their contribution in the viva.

### Team split

The plan is a four-week build with one owner per layer so each member can explain their own work in the viva (10 marks). It is written for three people; with four, Member D takes design, testing, and the report.

| Member | Owns | Deliverables |
|---|---|---|
| A: Backend + AI | Backend and AI | FastAPI, Gemini integration, `/trips/generate`, regenerate, packing rules, permit logic, checklist APIs, Swagger, Render deploy, pytest |
| B: Mobile UI | Expo app, navigation, design system, all screens | S1–S12, components library, API client, loading/error states |
| C: Data + offline + safety | Supabase schema + RLS, seed data, research, offline pack, SOS, weather | `schema.sql`, seed CSVs for 20 destinations with sources, SQLite sync, SOS flow |
| Everyone | Figma, testing on real phones, report, slides | Each person presents their own layer |

### Four-week roadmap diagram transcription (PDF page 22)

The graphic is titled **“Four weekly phases, each ending in a working gate.”** It says Week 1 starts the day the team signs off the document. Each gate is a short demo to the whole team; nothing from the next week starts until the current gate passes on a real phone.

| Week / phase | Work items | Gate |
|---|---|---|
| Week 1 · Foundation | Repo, Supabase schema; seed 10 destinations; auth + tab navigation; Figma screens final | Login + seed DB |
| Week 2 · AI planner | Plan form (3 steps); generate API + Gemini; trip overview screen; day detail + edit | Plan end to end |
| Week 3 · Remote kit | Packing rules engine; permit checklist; Explore + culture; seed all 20 places | All P0 features |
| Week 4 · Ship | Offline pack + SOS; weather + alerts; testing, APK build; report + slides | Demo-ready APK |

### Definition of done for each feature

- Works on a real Android phone (not only the emulator).
- Has loading, empty, and error states.
- Matches the Figma design.
- Merged to `main` through a reviewed pull request.
- Owner can explain the code line by line.

## Rubric, presentation, viva, and risks (PDF pages 22–25)

The project aims for the **“Excellent”** band of the Mobile Application Development Lab rubric (50 marks): SDGs 10, UI and architecture 20, viva 10, presentation 10. The PDF gives Review 1 (UI design) as **9–13 Nov 2026**, and Review 2 (demo + report) as **30 Nov–4 Dec 2026**, with a note to confirm the current deadline with the lab coordinator.

| Parameter | Marks | What “Excellent” needs | How Yatri covers it |
|---|---:|---|---|
| SDG alignment | 10 | SDGs mapped to targets; real problem and impact explained | SDG 8.9 primary, 12.b, 11.4, 3; one slide mapping each SDG to a feature |
| UI design and architecture | 20 | Clean, consistent, responsive UI; smooth navigation; modular architecture; all planned features working | Design system + Figma; 12 screens; layered app/backend/data; all P0 features done |
| Viva | 10 | Accurate answers; understands concepts, design decisions, own contribution | One owner per layer; questions below |
| Presentation | 10 | Well structured, confident, everyone speaks, on time | 8 slides, 2 minutes per person, live demo |

### Slide outline (8 slides)

1. Title, team, one-line pitch.
2. Problem (with a real example: a first-time traveller heading somewhere remote).
3. SDG mapping.
4. Solution and features.
5. Architecture diagram and tech stack.
6. Live demo: plan a trip to a remote destination → permit alert → packing → culture → offline → SOS.
7. Challenges and what was learned.
8. Future scope and thank you.

### Likely viva questions and suggested points

- **Why call the AI from the backend and not the app?** API-key safety, validation, and injecting verified facts.
- **How do you stop the AI from inventing permit rules?** Permits come from the database; the prompt forbids guessing; Pydantic validation.
- **How does offline mode work, and what happens to changes made offline?** SQLite + `pending_sync` queue, last write wins.
- **Why React Native/Expo over native Kotlin or Flutter?** One codebase, the team knows React, fast testing.
- Explain the database schema and why activities are `jsonb`.
- **How does the packing list decide what to add?** Rule table by altitude, season, activity, and connectivity.
- **How is user data protected?** Supabase Auth JWT, Row Level Security, no background location.
- **What happens if Gemini is down?** Retry once, then error state; saved trips still work.
- Which SDG target does this hit, and how would impact be measured?

### Risks, impact, and mitigation

The biggest risk is wrong facts (permits, road safety), not the code. This is why curated data with sources and `last_verified` dates is a core design choice.

| Risk | Impact | Mitigation |
|---|---|---|
| AI gives wrong or made-up information | User trusts a bad plan | Facts from DB only; schema validation; “verify locally” wording; disclaimer |
| Permit rules change | Traveller turned back at a check gate | Official links; `last_verified` shown; re-check seed data before demo |
| Gemini free-tier quota or outage during demo | Demo fails | Cache plans; pre-generate the demo trip; fallback provider in `llm.py` |
| Free hosting sleeps (cold start 30–60 s) | Slow first request in presentation | Hit `/health` 2 minutes before demo |
| Seed data takes longer than expected | Thin destination guides | Start research in Week 1; 10 strong destinations beats 30 thin ones |
| Sensitive regions (for example areas under travel advisories) | Safety | Show government advisories where they exist; never suggest restricted zones |
| Scope creep | P0 not finished | No P1 work before Gate 3 |

### Open questions for the team

- Does the lab require a specific framework (native Android/Kotlin, Flutter), or is React Native allowed?
- What is the current Review 2 / demo deadline?
- What is the final app name? (Yatri is a working name.)
- What is the team size and final role split?
- Which 10 destinations should be seeded first? Suggested destinations, spread across India: Spiti, Leh, Chopta, Gangtok, Ziro, Jaisalmer, Rann of Kutch, Hampi, Munnar, Havelock Island.

### Future scope

- Homestay and guide bookings with payments.
- Community-verified road-status updates, with moderation.
- Offline map tiles and GPS route tracking.
- Regional-language UI (Hindi, Assamese, Bengali).
- Group trips with shared editing and split expenses.
- Partnerships with state tourism departments for verified data.

## Notes on the source

- The source has a minor stack inconsistency: F1 mentions Firebase Auth, while later architecture and implementation sections specify Supabase Auth. Both mentions are preserved here as written.
- Page 1’s date/byline text is partially garbled in PDF text extraction (“Dec 9, 2026 � ani”); the readable date is December 9, 2026.
- The PDF presents permit claims as seed data to verify before a demo; the Markdown preserves those claims and citations as source content rather than independently validating them.
