"""Enrich remote destination seed rows from open, properly licensed APIs.

Uses:
- OpenStreetMap Nominatim (candidate coordinates, 1 req/sec policy)
- OpenStreetMap Overpass API (mapped ATMs, fuel, hospitals within 15 km)
- Open-Meteo Elevation API (Copernicus DEM 90 m approximate elevation)
- Open-Meteo Historical Weather Archive (5-year monthly precipitation & temp normals)

Never invents permit rules or verified phone numbers. Enriched rows are marked
`needs_review` and keep existing curated destinations untouched.

Usage (from backend/):
    uv run python -m scripts.enrich_destinations [--dry-run]
"""

from __future__ import annotations

import argparse
import csv
import time
from dataclasses import dataclass
from datetime import date
from pathlib import Path

import httpx

USER_AGENT = "YatriMiniProject/0.1 (destination-research-enrichment)"
NOMINATIM_URL = "https://nominatim.openstreetmap.org/search"
OVERPASS_URLS = ("https://overpass-api.de/api/interpreter",)
ELEVATION_URL = "https://api.open-meteo.com/v1/elevation"
ARCHIVE_URL = "https://archive-api.open-meteo.com/v1/archive"
SEED_VERSION = "2026.12-2"
TODAY_ISO = date.today().isoformat()


@dataclass(frozen=True)
class DestinationSpec:
    id: str
    name: str
    state: str
    district: str
    access_point: str
    nominatim_query: str
    overview: str
    how_to_reach: str
    road_access_note: str
    network_quality: str
    network_note: str


REMOTE_SPECS: tuple[DestinationSpec, ...] = (
    DestinationSpec(
        id="tawang",
        name="Tawang",
        state="Arunachal Pradesh",
        district="Tawang",
        access_point="Tawang town",
        nominatim_query="Tawang, Arunachal Pradesh, India",
        overview=(
            "A high-altitude Himalayan valley town in western Arunachal Pradesh known for "
            "Tawang Monastery, alpine lakes, and Monpa villages."
        ),
        how_to_reach=(
            "Reach Tezpur or Guwahati (air/rail), then travel by road via Bomdila and Sela Pass "
            "or Sela Tunnel; allow a full day or an overnight stop on the climb."
        ),
        road_access_note=(
            "High mountain highway with snow/ice in winter and landslide risk in monsoon. "
            "Check BRO/local advisories before travel."
        ),
        network_quality="limited",
        network_note=(
            "Indicative only: coverage in Tawang town, weak or absent on high passes and outer "
            "valleys. Check operator maps."
        ),
    ),
    DestinationSpec(
        id="mechuka",
        name="Mechuka",
        state="Arunachal Pradesh",
        district="Shi Yomi",
        access_point="Mechuka (Menchukha) town",
        nominatim_query="Mechuka, Arunachal Pradesh, India",
        overview=(
            "A quiet pine-and-river valley in Shi Yomi near the eastern Himalaya, home to "
            "Memba communities, wooden bridges, and riverside pastures."
        ),
        how_to_reach=(
            "Fly or take a train to Dibrugarh or Pasighat, continue by road to Aalo (Along), "
            "and take a shared sumo or cab up to Mechuka."
        ),
        road_access_note=(
            "Single-lane hill road beyond Aalo with monsoon landslides and occasional winter "
            "closures; verify locally."
        ),
        network_quality="limited",
        network_note=(
            "Indicative only: patchy coverage in Mechuka town and little to none along the valley "
            "approach. Verify locally."
        ),
    ),
    DestinationSpec(
        id="champhai",
        name="Champhai",
        state="Mizoram",
        district="Champhai",
        access_point="Champhai town",
        nominatim_query="Champhai, Mizoram, India",
        overview=(
            "A ridge-top town in eastern Mizoram overlooking terraced valleys and distant Chin "
            "hills, near Rih Dil border viewpoints and Murlen hill forests."
        ),
        how_to_reach=(
            "Fly to Lengpui (Aizawl) or reach Silchar by rail, then take a shared sumo or cab "
            "east from Aizawl to Champhai (around 6–8 hours by hill road)."
        ),
        road_access_note=(
            "Winding hill road from Aizawl; heavy monsoon rain can trigger delays and slips."
        ),
        network_quality="limited",
        network_note=(
            "Indicative only: coverage around Champhai town, patchy in surrounding villages and "
            "forest stretches."
        ),
    ),
    DestinationSpec(
        id="ukhrul",
        name="Ukhrul",
        state="Manipur",
        district="Ukhrul",
        access_point="Ukhrul town",
        nominatim_query="Ukhrul, Manipur, India",
        overview=(
            "A misty Naga hill district headquarters known for Tangkhul villages, limestone "
            "caves, and the seasonal Shirui Lily ridge."
        ),
        how_to_reach=(
            "Fly to Imphal (nearest airport) or take a train to Dimapur, then travel northeast "
            "from Imphal to Ukhrul by shared taxi or bus (approx. 3–4 hours)."
        ),
        road_access_note=(
            "Hill highway from Imphal; check current local travel and road advisories before "
            "planning."
        ),
        network_quality="limited",
        network_note=(
            "Indicative only: mobile coverage in Ukhrul town, weak or absent on ridges and trails."
        ),
    ),
    DestinationSpec(
        id="agatti",
        name="Agatti Island",
        state="Lakshadweep",
        district="Lakshadweep",
        access_point="Agatti Island",
        nominatim_query="Agatti, Lakshadweep, India",
        overview=(
            "A narrow coral atoll in Lakshadweep with shallow turquoise lagoons, coconut "
            "groves, and reef access—one of the few islands with an airstrip."
        ),
        how_to_reach=(
            "Fly from Kochi (COK) to Agatti Airport, or take passenger vessels operated by "
            "Lakshadweep Administration from Kochi when scheduled."
        ),
        road_access_note=(
            "Inter-island boat transfers and flights depend on sea state and monsoon swells; "
            "verify schedules and permit validity before departure."
        ),
        network_quality="limited",
        network_note=(
            "Indicative only: BSNL/Airtel island connectivity can be slow or drop in bad weather."
        ),
    ),
    DestinationSpec(
        id="gurez",
        name="Gurez Valley",
        state="Jammu and Kashmir",
        district="Bandipora",
        access_point="Dawar (Gurez)",
        nominatim_query="Dawar, Gurez, Jammu and Kashmir, India",
        overview=(
            "A secluded high-mountain valley along the Kishanganga river beneath Habba Khatoon "
            "peak, known for Dard-Shin log villages and alpine meadows."
        ),
        how_to_reach=(
            "Travel from Srinagar via Bandipora and cross Razdan Pass (~3,500 m+) by cab or "
            "shared sumo into Dawar."
        ),
        road_access_note=(
            "Razdan Pass closes for heavy winter snow (typically Nov–Apr); check Bandipora "
            "traffic police updates before travel."
        ),
        network_quality="limited",
        network_note=(
            "Indicative only: limited mobile coverage around Dawar; prepaid SIMs from outside J&K "
            "often do not work."
        ),
    ),
    DestinationSpec(
        id="chitkul",
        name="Chitkul",
        state="Himachal Pradesh",
        district="Kinnaur",
        access_point="Chitkul village",
        nominatim_query="Chitkul, Kinnaur, Himachal Pradesh, India",
        overview=(
            "The last inhabited village along the Baspa River valley in Kinnaur, surrounded by "
            "wooden slate-roofed homes, apple orchards, and snow-dusted peaks."
        ),
        how_to_reach=(
            "Travel by road from Shimla or Chandigarh via Rampur and Karcham, turning up the "
            "Baspa Valley through Sangla to Chitkul."
        ),
        road_access_note=(
            "Narrow cliff-cut valley road beyond Karcham; winter snow closes access beyond "
            "Sangla/Rakcham and monsoon landslides occur."
        ),
        network_quality="limited",
        network_note=(
            "Indicative only: patchy connectivity in Chitkul village; download offline maps in "
            "Shimla or Sangla."
        ),
    ),
    DestinationSpec(
        id="munsiyari",
        name="Munsiyari",
        state="Uttarakhand",
        district="Pithoragarh",
        access_point="Munsiyari town",
        nominatim_query="Munsiyari, Pithoragarh, Uttarakhand, India",
        overview=(
            "A remote Kumaon mountain settlement facing the Panchachuli massif and serving as "
            "the trailhead for the Johar and Milam valleys."
        ),
        how_to_reach=(
            "Take a train to Kathgodam or Haldwani, then continue by shared taxi or bus via "
            "Almora/Bageshwar or Thal (8–10 hours on mountain roads)."
        ),
        road_access_note=(
            "Long mountain approaches via Kalamuni Top can see monsoon landslides and winter "
            "snow/black ice."
        ),
        network_quality="limited",
        network_note=(
            "Indicative only: coverage in Munsiyari bazaar, dropping quickly along trekking trails."
        ),
    ),
)


def derive_seasons(
    monthly_precip_mm: dict[int, float], monthly_temp_c: dict[int, float]
) -> tuple[list[int], list[int], list[int]]:
    """Derive (best_months, monsoon_months, winter_months) from 12-month climate normals."""
    if len(monthly_precip_mm) != 12 or len(monthly_temp_c) != 12:
        raise ValueError("Need 12 months of precipitation and temperature data")

    max_precip = max(monthly_precip_mm[m] for m in (5, 6, 7, 8, 9, 10))
    monsoon_months: list[int] = []
    for m in (5, 6, 7, 8, 9, 10):
        p = monthly_precip_mm[m]
        if monthly_temp_c[m] <= 5.0:
            continue
        if max_precip >= 120.0:
            if p >= max(120.0, 0.45 * max_precip):
                monsoon_months.append(m)
        elif max_precip >= 50.0 and m in (6, 7, 8, 9) and p >= 0.65 * max_precip:
            monsoon_months.append(m)

    winter_months = [m for m in range(1, 13) if monthly_temp_c[m] <= 10.0]

    best_months = [
        m
        for m in range(1, 13)
        if m not in monsoon_months and monthly_temp_c[m] >= 5.0 and monthly_precip_mm[m] < 140.0
    ]
    if not best_months:
        best_months = [m for m in range(1, 13) if m not in monsoon_months]

    return best_months, monsoon_months, winter_months


def format_poi_note(kind: str, count: int | None, access_point: str, radius_km: int = 15) -> str:
    """Format a restrained, source-honest note from an OpenStreetMap Overpass POI count."""
    if count is None:
        return f"Unknown near {access_point} — verify locally."
    if kind == "atm":
        if count > 0:
            return (
                f"{count} ATM(s) mapped on OpenStreetMap within {radius_km} km of {access_point} "
                "— verify locally and carry cash."
            )
        return (
            f"None mapped on OpenStreetMap within {radius_km} km of {access_point} — verify "
            "locally and carry cash."
        )
    if kind == "fuel":
        if count > 0:
            return (
                f"{count} fuel station(s) mapped on OpenStreetMap within {radius_km} km of "
                f"{access_point} — verify availability locally."
            )
        return (
            f"None mapped on OpenStreetMap within {radius_km} km of {access_point} — tank up "
            "before entering and verify locally."
        )
    if kind == "hospital":
        if count > 0:
            return (
                f"{count} clinic/hospital(s) mapped on OpenStreetMap within {radius_km} km of "
                f"{access_point} — capability and contacts not verified."
            )
        return (
            f"None mapped on OpenStreetMap within {radius_km} km of {access_point} — verify "
            "nearest medical facility locally."
        )
    raise ValueError(f"Unknown POI kind: {kind}")


def geocode_nominatim(client: httpx.Client, query: str) -> tuple[float, float]:
    resp = client.get(
        NOMINATIM_URL,
        params={"q": query, "format": "jsonv2", "limit": 1, "countrycodes": "in"},
        headers={"User-Agent": USER_AGENT},
        timeout=20.0,
    )
    resp.raise_for_status()
    items = resp.json()
    if not items:
        raise RuntimeError(f"Nominatim returned no match for: {query}")
    return round(float(items[0]["lat"]), 4), round(float(items[0]["lon"]), 4)


def fetch_elevation_m(client: httpx.Client, lat: float, lon: float) -> int:
    resp = client.get(
        ELEVATION_URL,
        params={"latitude": lat, "longitude": lon},
        timeout=20.0,
    )
    resp.raise_for_status()
    elevs = resp.json().get("elevation") or []
    if not elevs:
        raise RuntimeError(f"Elevation API returned empty result for {lat},{lon}")
    return max(0, round(float(elevs[0])))


def fetch_climate_normals(
    client: httpx.Client, lat: float, lon: float
) -> tuple[dict[int, float], dict[int, float]]:
    resp = client.get(
        ARCHIVE_URL,
        params={
            "latitude": lat,
            "longitude": lon,
            "start_date": "2020-01-01",
            "end_date": "2024-12-31",
            "daily": "precipitation_sum,temperature_2m_mean",
            "timezone": "Asia/Kolkata",
        },
        timeout=30.0,
    )
    resp.raise_for_status()
    daily = resp.json()["daily"]
    precip_by_year_month: dict[tuple[int, int], float] = {}
    temp_by_month: dict[int, list[float]] = {m: [] for m in range(1, 13)}

    for day_str, p, t in zip(
        daily["time"], daily["precipitation_sum"], daily["temperature_2m_mean"], strict=True
    ):
        year = int(day_str[:4])
        month = int(day_str[5:7])
        if p is not None:
            precip_by_year_month[(year, month)] = precip_by_year_month.get((year, month), 0.0) + p
        if t is not None:
            temp_by_month[month].append(float(t))

    monthly_precip: dict[int, float] = {}
    monthly_temp: dict[int, float] = {}
    for m in range(1, 13):
        totals = [v for (yr, mo), v in precip_by_year_month.items() if mo == m]
        monthly_precip[m] = round(sum(totals) / len(totals), 1) if totals else 0.0
        temps = temp_by_month[m]
        monthly_temp[m] = round(sum(temps) / len(temps), 1) if temps else 15.0
    return monthly_precip, monthly_temp


def fetch_overpass_counts(
    client: httpx.Client, lat: float, lon: float, radius_m: int = 15000
) -> dict[str, int] | None:
    query = (
        "[out:json][timeout:12];("
        f'nwr["amenity"="atm"](around:{radius_m},{lat},{lon});'
        f'nwr["amenity"="fuel"](around:{radius_m},{lat},{lon});'
        f'nwr["amenity"="hospital"](around:{radius_m},{lat},{lon});'
        f'nwr["amenity"="clinic"](around:{radius_m},{lat},{lon});'
        ");out tags center;"
    )
    for url in OVERPASS_URLS:
        try:
            resp = client.post(
                url,
                data={"data": query},
                headers={"User-Agent": USER_AGENT, "Accept": "application/json"},
                timeout=15.0,
            )
            resp.raise_for_status()
            if not resp.text.strip().startswith("{"):
                continue
            elements = resp.json().get("elements", [])
            counts = {"atm": 0, "fuel": 0, "hospital": 0}
            for el in elements:
                amenity = el.get("tags", {}).get("amenity")
                if amenity == "atm":
                    counts["atm"] += 1
                elif amenity == "fuel":
                    counts["fuel"] += 1
                elif amenity in ("hospital", "clinic"):
                    counts["hospital"] += 1
            return counts
        except Exception:  # noqa: BLE001
            continue
    return None


def _months_str(months: list[int]) -> str:
    return "|".join(str(m) for m in months)


def enrich_all(client: httpx.Client) -> list[dict[str, str]]:
    rows: list[dict[str, str]] = []
    for idx, spec in enumerate(REMOTE_SPECS):
        if idx > 0:
            time.sleep(1.1)  # Nominatim 1 req/sec policy
        lat, lon = geocode_nominatim(client, spec.nominatim_query)
        alt_m = fetch_elevation_m(client, lat, lon)
        precip, temp = fetch_climate_normals(client, lat, lon)
        best, monsoon, winter = derive_seasons(precip, temp)
        pois = fetch_overpass_counts(client, lat, lon)

        rows.append(
            {
                "id": spec.id,
                "name": spec.name,
                "state": spec.state,
                "district": spec.district,
                "access_point": spec.access_point,
                "latitude": f"{lat:.4f}",
                "longitude": f"{lon:.4f}",
                "altitude_m": str(alt_m),
                "altitude_note": (
                    "Approximate elevation sampled from Copernicus DEM via Open-Meteo; "
                    "verify before relying on it."
                ),
                "overview": spec.overview,
                "how_to_reach": spec.how_to_reach,
                "best_months": _months_str(best),
                "monsoon_months": _months_str(monsoon),
                "winter_months": _months_str(winter),
                "road_access_note": spec.road_access_note,
                "network_quality": spec.network_quality,
                "network_note": spec.network_note,
                "nearest_atm_note": format_poi_note(
                    "atm", None if pois is None else pois["atm"], spec.access_point
                ),
                "nearest_fuel_note": format_poi_note(
                    "fuel", None if pois is None else pois["fuel"], spec.access_point
                ),
                "nearest_hospital_note": format_poi_note(
                    "hospital", None if pois is None else pois["hospital"], spec.access_point
                ),
                "emergency_number": "112",
                "status": "active",
                "review_status": "needs_review",
                "seed_version": SEED_VERSION,
            }
        )
        print(
            f"[{spec.id}] lat={lat:.4f}, lon={lon:.4f}, alt={alt_m}m, "
            f"best={best}, monsoon={monsoon}, winter={winter}, pois={pois}",
            flush=True,
        )
    return rows


def merge_destinations_csv(seed_dir: Path, new_rows: list[dict[str, str]]) -> None:
    path = seed_dir / "destinations.csv"
    with path.open(newline="", encoding="utf-8") as f:
        reader = csv.DictReader(f)
        fieldnames = list(reader.fieldnames or [])
        existing = list(reader)

    by_id = {r["id"]: r for r in new_rows}
    merged: list[dict[str, str]] = []
    seen: set[str] = set()
    for r in existing:
        rid = r["id"]
        merged.append(by_id.get(rid, r))
        seen.add(rid)
    for r in new_rows:
        if r["id"] not in seen:
            merged.append(r)

    with path.open("w", newline="", encoding="utf-8") as f:
        writer = csv.DictWriter(f, fieldnames=fieldnames)
        writer.writeheader()
        writer.writerows(merged)


def main() -> None:
    parser = argparse.ArgumentParser(description="Enrich remote Yatri destinations via open APIs.")
    parser.add_argument(
        "--dry-run", action="store_true", help="Fetch and print without writing CSV."
    )
    args = parser.parse_args()

    repo_root = Path(__file__).resolve().parents[2]
    seed_dir = repo_root / "data" / "seed"

    with httpx.Client() as client:
        rows = enrich_all(client)

    if args.dry_run:
        print(f"Dry run complete: {len(rows)} destinations enriched (no files written).")
        return

    merge_destinations_csv(seed_dir, rows)
    print(f"Updated {seed_dir / 'destinations.csv'} with {len(rows)} enriched destinations.")


if __name__ == "__main__":
    main()
