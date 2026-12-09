# Yatri Features

This document collects the feature set described in the project proposal PDF. It preserves the proposal's feature IDs and priorities. Yatri is a working name.

## Product summary

Yatri is an Android/iOS trip planner for remote and offbeat places in India. A traveller provides a destination, dates, budget, group type, pace, and interests; the app creates an editable day-by-day itinerary, destination information, permit/document and packing checklists, and culture guidance. A saved trip is intended to be usable offline.

The product is designed for mountains, forests, islands, deserts, and small villages where generic city-focused travel apps may not provide permit, road, connectivity, ATM, safety, and etiquette information.

## Core product capabilities

1. **AI trip planning:** Generate a structured day-by-day itinerary from the traveller's trip details and verified destination facts.
2. **Remote-travel kit:** Provide permit and document requirements, packing recommendations based on altitude/season/activities, and practical connectivity, ATM, and fuel notes.
3. **Culture guide:** Provide destination cards about local communities, festivals, food, etiquette, and useful phrases.
4. **Offline trip pack:** Save the itinerary, checklists, culture cards, emergency numbers, and map tiles on the phone.
5. **Safety layer:** Provide district emergency contacts, trip sharing with family, and an SOS flow that can prepare an SMS when there is no data.

## Prioritized feature list

| ID | Feature | What it does | Priority |
|---|---|---|---|
| F1 | Sign up / log in | Email and Google sign-in (Firebase Auth); guest mode for browsing | P0 |
| F2 | Trip planner (AI) | Form for destination, start/end dates, budget (INR), group type, pace, and interests. The AI returns a day-by-day itinerary as JSON, displayed as day cards. | P0 |
| F3 | Edit itinerary | Reorder, delete, or add activities; regenerate one day; save the trip. | P0 |
| F4 | Destination guide | Per-destination page with overview, best season, how to reach, permits, connectivity, ATMs/fuel, and culture cards. | P0 |
| F5 | Smart packing list | Generated from altitude, season, weather forecast, activities, and trip length; tick-off checklist; add personal items. | P0 |
| F6 | Permit and document checklist | Permit needed (ILP / PAP / none) by state and nationality, required documents, fee, official link, and tick-off. | P0 |
| F7 | Offline trip pack | Download itinerary, checklists, culture cards, and emergency numbers to local storage. | P1 |
| F8 | Safety: SOS + share trip | SOS button prepares an SMS with last GPS location for emergency contacts; create a read-only trip link. | P1 |
| F9 | AI chat assistant | “Ask Yatri” answers trip-context questions, such as “Is Ziro OK in July?” | P1 |
| F10 | Weather + alerts | 7-day forecast per stop; warning banner for heavy rain / landslide season. | P1 |
| F11 | Budget tracker | Compare planned and actual spend by category; split among group members. | P2 |
| F12 | Phrasebook | 20–30 common phrases in each region's local language, with transliteration. | P2 |
| F13 | Local stays and guides | Curated list of homestays and guides with a “support local” tag. | P2 |
| F14 | Map view | Show itinerary stops and route lines on a map; offline map tiles are a later addition. | P2 |

The MVP in the proposal is F1–F6. It says to complete these P0 features end to end before beginning P1 work because the project rubric awards marks for planned features being implemented. F7–F10 are P1, and F11–F14 are P2.

## Detailed feature behavior

### Trip planning and itinerary

- Trip inputs: destination, start and end dates, budget in INR, group type, pace, and interests.
- Interests named in the proposal: nature, culture, trekking, food, festivals, and photography.
- Generated plan: summary, estimated budget, days, dates, sleep base, travel notes, timed activities, duration, optional cost, support-local marker, tips, and warnings.
- Users can edit activities, reorder or remove them, add activities, regenerate a day with an optional note, and save a trip.
- Limits proposed for AI generation: trips of 1–15 days and 1–5 destinations; same form can use a 24-hour cache; 10 generations per user per day.
- AI screens display: “AI suggestions: confirm timings and permits before travel.”

### Destination, permits, and remote-travel information

The proposal says permit, safety, and culture facts come from a curated database rather than AI memory. Each permit record should include an official source link and a `last_verified` date. The destination guide and remote-travel data include:

- Overview, best season, how to reach, altitude, and destination/state context.
- Permit status and requirements, including ILP/PAP/none, who needs a permit, documents, fees, application steps, and official links.
- Network quality (good / patchy / none, by operator if known), nearest ATM and fuel, nearest hospital, police and district emergency number.
- Typical road condition, road-open months, landslide season, altitude risks, and relevant seasonal warnings.
- A permit-required stop raises a red “Required before you travel” card at the top of the trip until the user ticks it off.
- The proposal suggests seed data for 20–25 destinations across mountains/high-altitude areas, ILP states, islands, forests/wildlife areas, deserts/border areas, and rural/offbeat villages.

### Packing list

The packing list is rule-based, with the AI allowed to add at most five optional extras and a reason for each. Proposed rules:

| Trigger | Items |
|---|---|
| Every trip | ID originals and photocopies, permit printouts, power bank, cash, basic medicines, reusable water bottle |
| Stop above 2,500 m | Heavy jacket, thermals, gloves, woollen cap, lip balm, sunscreen, altitude-sickness note to consult a doctor |
| Monsoon months | Rain jacket, waterproof bag covers, quick-dry clothes, leech socks, extra-day buffer |
| Minimum temperature below 5 °C | Layers, thermal flask, warm socks |
| Trekking | Trekking shoes, trekking pole, headlamp, first-aid kit |
| Monastery / religious site | Modest clothes covering shoulders and knees |
| Low/no network | Downloaded offline maps, printed itinerary, written emergency numbers |
| Trip over 7 days | Laundry kit, extra power bank |

### Culture guide

Each destination is proposed to have 4–6 cards, written from official tourism sources and checked against a second source. Card topics include:

- Communities and who lives in the destination (examples in the proposal: Buddhist communities in Ladakh, Toda in the Nilgiris, and Bishnoi villages in Rajasthan).
- Etiquette: ask before photographing people; remove shoes at monasteries and walk clockwise; ask permission before entering a village or private land; do not touch sacred objects; respect community-run village rules and fees.
- Festivals: name, month, and what happens (examples: Losar, Onam, Pushkar fair).
- Food: signature dishes and relevant vegetarian/dietary notes.
- Phrases: hello, thank you, how much, and help.

### Offline and safety behavior

- A user downloads an offline pack containing the trip and checklists, culture cards, emergency contacts, and destination images; the proposal also mentions map tiles in the broader product pitch, with offline map tiles later in F14.
- On launch without network, the app reads trip data from local storage and shows an Offline banner.
- Checklist edits made offline enter a pending-sync queue and sync when the network returns (last write wins).
- SOS is activated with a two-second long press, obtains current or last-known location, and opens the phone's SMS app with emergency contacts and a prefilled message. The user confirms sending in the SMS app.
- Provide a one-tap call to 112 and a destination district helpline.
- Pre-trip safety checklist: emergency contacts added, offline pack downloaded, permit ticked, altitude note read.
- Altitude warnings are proposed when sleeping altitude rises by more than about 1,000 m/day above 3,000 m; suggest a rest day.
- Monsoon banner appears when trip dates overlap destination `monsoon_months`, with landslide-risk information and buffer-day advice.
- Location is read only when SOS is pressed; it is not tracked in the background or stored on the server.

### Additional planned features

- **AI chat:** POST `/chat` accepts a question, optional trip summary, and destination facts; answers briefly and says “verify locally” if facts are missing.
- **Weather:** proxy forecast from Open-Meteo, cached for 3 hours; proposal lists a 7-day forecast per stop.
- **Budget:** track planned versus actual spending by category and split costs among group members.
- **Phrasebook:** 20–30 regional phrases with transliteration.
- **Local listings:** curated homestays, guides, eateries, and crafts with name, contact, price range, and `support_local` indicator.
- **Map:** show itinerary stops and route lines; offline tiles are later scope.
- **SDG impact measurements:** count suggested local businesses per itinerary; show a responsible score on completed trips; track culture-card views before arrival; track safety checklist completion before travel.

## Screens and navigation named in the proposal

The app has a four-tab bottom bar: **Home, Trips, Explore, Profile**. The proposal names 12 screens:

| Screen | Main elements |
|---|---|
| Splash + onboarding (3 slides) | Plan with AI, travel prepared, respect local culture; Get started |
| Login / sign up | Email, Google, continue as guest |
| Home | Greeting, plan-new-trip card, upcoming trip, featured offbeat destinations |
| Plan trip form (3 steps) | Where/when; budget/group/pace; interests chips |
| Generating | Loading animation and travel tips |
| Trip overview | Header image, dates, budget, permit/monsoon alerts; Itinerary / Packing / Permits / Culture tabs |
| Day detail | Activity timeline, travel note, regenerate day, edit, map button |
| Packing list | Grouped checklist, progress bar, add item |
| Permits and documents | Permit card per state, documents, fee, official-site button, tick-off |
| Explore / destination | Search, state filter, destination guide and culture cards |
| Safety / SOS | Emergency contacts, SOS, share trip, district helplines |
| Profile and settings | Saved trips, offline downloads, emergency contacts, language, log out |

## Items explicitly out of scope in the proposal

- Bookings and payments.
- User reviews.
- Real-time road-status data from government feeds.

## Source consistency note

The proposal's F1 feature row specifies Firebase Auth, while its later architecture and technology sections specify Supabase Auth. Both original references are retained here; the implementation should choose one authentication approach.
