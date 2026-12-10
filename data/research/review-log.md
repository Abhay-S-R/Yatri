# Review log

Seed version: **2026.12-2** · updated 2026-12-10 · recheck before every demo.

## What is in the seed and how confident we are

| Area | Status | Notes |
|---|---|---|
| Ziro / Tawang / Mechuka ILP (domestic) | `approved` (desk) | From the Arunachal eILP portal and the 2026 ILP Gazette cited in `research_notes/permits.md`. **Second reviewer must re-open the portal and sign off.** |
| Dzükou ILP (domestic) | `approved` (desk) | From the Nagaland ILP portal FAQ (ILP required for non-indigenous visitors, incl. Indians; fully online since 1 Jan 2025). **Second reviewer sign-off pending.** |
| Champhai ILP (domestic) | `approved` (desk) | From the Mizoram ILP portal (`ilp.mizoram.gov.in`) cited in `research_notes/permits.md`. **Second reviewer sign-off pending.** |
| Ukhrul ILP (domestic) | `approved` (desk) | From the Manipur ILP portal (`manipurilponline.mn.gov.in`) cited in `research_notes/permits.md`. **Second reviewer sign-off pending.** |
| Agatti Entry Permit (domestic) | `approved` (desk) | From the Lakshadweep Entry Permit portal (`lakshadweep.gov.in/tourism/entry-permit/`) cited in `research_notes/permits.md`. **Second reviewer sign-off pending.** |
| Dzükou ILP (foreign) | `needs_confirmation` | Nagaland Police page and ILP portal conflict. Do not resolve without written confirmation. |
| Ziro PAP (foreign) | `needs_confirmation` | Out of scope (foreign travellers unsupported). |
| Spiti / Gurez / Chitkul / Munsiyari permits (domestic) | `needs_confirmation` | Not researched from an official source. Shown as "needs confirmation", never "not required". |
| Majuli permit | no rule | Resolver returns `unknown` ("does not mean no permit is needed"). |
| Emergency number 112 | `approved` | MHA ERSS page. Local numbers deliberately omitted until checked with the authority. |
| Coordinates | `needs_review` | Candidate access-point coordinates (OSM Nominatim / desk research); verify against OSM/official map (ODbL attribution). |
| Altitude | `needs_review` | Approximate (Copernicus DEM 90 m via Open-Meteo for the 8 added destinations; desk research for initial 4). **Cross-check before the demo.** |
| Season months, access notes | `needs_review` | Derived from Open-Meteo 2020–2024 historical normals for the 8 added destinations; confirm with state tourism pages. |
| Network quality | `needs_review` | Indicative only; check operator maps / TRAI Network Anubhav. Majuli left `unknown`. |
| Hospital / ATM / fuel | `needs_review` | OSM Overpass 15 km query counts or "Unknown — verify locally"; no phone numbers or capability claims. |
| Culture cards | `needs_review` | Original wording, general visitor etiquette only. Need a local/community reviewer. Hidden when `YATRI_SHOW_UNREVIEWED_CONTENT=false`. |

## Sign-off checklist (Task 1.6)

- [ ] Data owner and second reviewer named for each destination (`destination-shortlist.md`).
- [ ] Both ILP rules re-verified on the official portals; `verified_at` updated.
- [ ] Spiti altitude cross-checked (official source or DEM, recorded as approximate).
- [ ] All outbound URLs open and point to the responsible authority.
- [ ] Culture cards reviewed; set `review_status=approved` in `data/seed/culture_cards.csv`.
- [ ] Destination rows moved to `approved` once their facts are checked.
- [ ] For the demo, set `YATRI_SHOW_UNREVIEWED_CONTENT=false` if any content is still unreviewed.
- [ ] Bump `seed_version` and re-run `uv run python -m scripts.manage seed`.
