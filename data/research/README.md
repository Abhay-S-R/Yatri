# Research data

Working sheets for the destination dataset. One fact per row so every value can be traced to a source.

| File | Contents |
|---|---|
| `destination-shortlist.md` | The 4 chosen destinations, access points, supported traveller group, owners |
| `source-register.csv` | Every source: publisher, URL, retrieved date, licence/permission notes, attribution |
| `destination-facts.csv` | One row per destination fact with source, status and verifier |
| `culture-cards.csv` | Culture/etiquette cards with review status |
| `review-log.md` | What has and hasn't been verified, and the sign-off checklist |

**Status values:** `verified`, `needs_review`, `needs_confirmation`, `unknown`, `verify_locally`.

Approved rows are copied into `data/seed/*.csv`, which is what the backend imports (`uv run python -m scripts.manage seed`). The importer fails loudly on duplicate IDs, unknown sources, or invalid statuses, and a blank permit status is rejected rather than defaulting to "not required".
