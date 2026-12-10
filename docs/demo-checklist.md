# Demo checklist

## Before the demo day
- [ ] Recheck the permit and emergency facts in `data/research/review-log.md`; update `verified_at` and re-seed.
- [ ] Backend deployed over HTTPS with `YATRI_ENV=demo`, a strong `YATRI_JWT_SECRET`, `YATRI_LLM_PROVIDER=gemini` + key (or `mock` as fallback).
- [ ] Android APK installed, built with `-PyatriApiUrl=https://<demo host>` (see `docs/deployment.md`). Profile tab shows the API URL.
- [ ] `GET /api/v1/health` returns `ok` from the phone's network. Free hosts may cold-start, so hit it 2 minutes before you begin.
- [ ] Demo account created; one trip already saved **and downloaded** as a fallback.

## Walkthrough (real Android phone)
1. Explore → open **Ziro Valley** → show permit = required, official link, last-verified date, sources.
2. Open **Majuli** → permit shows *unknown — verify locally* (never "not required").
3. Sign in / register.
4. Plan a trip: dates, budget, group, pace, interests → Generate.
5. Trip overview: itinerary with "AI estimate" labels → Packing tab (reasons, tick items, add one) → Permits tab.
6. Edit Day 1: change an activity → Save → back on the overview, the change is visible.
7. Download for offline → enable **airplane mode** → kill and reopen the app → Home → *Available offline* → open the trip → Offline banner, read-only.

## Failure states to rehearse
- [ ] Wrong password → error message.
- [ ] Airplane mode during generation → "No connection" error; saved trips unaffected.
- [ ] API down → error state with retry on Explore.
- [ ] Expired token (set `YATRI_ACCESS_TOKEN_MINUTES=1`) → returned to sign-in with "session expired".
- [ ] Open a trip that isn't downloaded while offline → clear "not downloaded" message.

## Security spot-checks
- [ ] `grep -ri "secret\|api_key\|password" app/src/main` finds no credentials; the only server setting is the public `API_BASE_URL`.
- [ ] No `.env` files committed; seed files contain no personal data.

## Fallback plan
If the network or the AI provider fails on stage, switch the backend to `YATRI_LLM_PROVIDER=mock` and use the pre-downloaded trip for the offline part.
