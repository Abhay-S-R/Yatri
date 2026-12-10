"""Deterministic packing / permit / document checklist rules.

Every item carries a reason. Unknown inputs never count as "false": they add an explicit
uncertainty item instead of silently skipping the safety-relevant gear."""

from dataclasses import dataclass
from datetime import date, timedelta

from app.services.permits import PermitDecision


@dataclass(frozen=True)
class RuleItem:
    kind: str  # packing | permit | document
    category: str
    label: str
    reason: str
    source_kind: str = "rule"  # rule | curated


@dataclass(frozen=True)
class TripFacts:
    start_date: date
    end_date: date
    interests: tuple[str, ...]
    altitude_m: int | None
    monsoon_months: tuple[int, ...] | None
    winter_months: tuple[int, ...] | None
    network_quality: str  # good | limited | none | unknown


HIGH_ALTITUDE_M = 2500
VERY_HIGH_ALTITUDE_M = 3500
COOL_ALTITUDE_M = 1500
LONG_TRIP_DAYS = 4


def trip_months(start: date, end: date) -> set[int]:
    months, d = set(), start
    while d <= end:
        months.add(d.month)
        d += timedelta(days=1)
    return months


def build_packing_list(facts: TripFacts) -> list[RuleItem]:
    items: list[RuleItem] = []
    add = items.append
    num_days = (facts.end_date - facts.start_date).days + 1
    months = trip_months(facts.start_date, facts.end_date)
    interests = set(facts.interests)

    # Always
    add(
        RuleItem(
            "packing",
            "health",
            "Basic first-aid kit",
            "Medical help can be far away on remote trips",
        )
    )
    add(
        RuleItem(
            "packing", "health", "Personal medicines + prescriptions", "Pharmacies may be limited"
        )
    )
    add(
        RuleItem(
            "packing", "electronics", "Phone charger and power bank", "Power can be unreliable"
        )
    )
    add(
        RuleItem(
            "packing", "money", "Cash in small notes", "Cards/UPI and ATMs may not work everywhere"
        )
    )
    add(
        RuleItem(
            "packing", "gear", "Reusable water bottle", "Reduce plastic waste; refill where safe"
        )
    )
    add(
        RuleItem(
            "packing",
            "clothing",
            "Comfortable walking shoes",
            "Most offbeat places involve walking",
        )
    )
    add(
        RuleItem(
            "packing",
            "safety",
            "Emergency number 112 saved",
            "National emergency response number (MHA ERSS)",
            "curated",
        )
    )

    if num_days >= LONG_TRIP_DAYS:
        add(
            RuleItem(
                "packing",
                "clothing",
                "Extra change of clothes + small laundry kit",
                f"{num_days}-day trip",
            )
        )

    # Altitude
    if facts.altitude_m is None:
        add(
            RuleItem(
                "packing",
                "clothing",
                "A warm layer (altitude not verified)",
                "Destination altitude is unknown — check conditions locally",
            )
        )
    elif facts.altitude_m >= HIGH_ALTITUDE_M:
        alt = f"Approx. {facts.altitude_m} m altitude"
        add(RuleItem("packing", "clothing", "Warm layers: fleece + insulated jacket", alt))
        add(
            RuleItem(
                "packing", "health", "Sunscreen SPF 50+, sunglasses, lip balm", f"{alt}: strong UV"
            )
        )
        add(
            RuleItem(
                "packing",
                "health",
                "Plan rest days to acclimatise; learn altitude-sickness signs",
                alt,
            )
        )
        if facts.altitude_m >= VERY_HIGH_ALTITUDE_M:
            add(
                RuleItem(
                    "packing",
                    "health",
                    "Talk to a doctor about high-altitude travel before you go",
                    f"{alt}: very high altitude",
                )
            )
    elif facts.altitude_m >= COOL_ALTITUDE_M:
        add(
            RuleItem(
                "packing",
                "clothing",
                "Light jacket or fleece for cool evenings",
                f"Approx. {facts.altitude_m} m altitude",
            )
        )

    # Season
    if facts.monsoon_months is None:
        add(
            RuleItem(
                "packing",
                "clothing",
                "Compact rain layer (season not verified)",
                "Rainy-season data for this destination is unknown",
            )
        )
    elif months & set(facts.monsoon_months):
        add(
            RuleItem(
                "packing", "clothing", "Rain jacket or poncho", "Trip overlaps the monsoon months"
            )
        )
        add(
            RuleItem(
                "packing",
                "gear",
                "Waterproof bag cover / dry bags",
                "Trip overlaps the monsoon months",
            )
        )
        add(
            RuleItem("packing", "clothing", "Quick-dry clothes", "Trip overlaps the monsoon months")
        )
        if "trekking" in interests:
            add(RuleItem("packing", "gear", "Leech socks / salt for trails", "Monsoon trekking"))

    if facts.winter_months is None:
        add(
            RuleItem(
                "packing",
                "clothing",
                "Check night temperatures before packing",
                "Winter-season data for this destination is unknown",
            )
        )
    elif months & set(facts.winter_months):
        add(
            RuleItem(
                "packing",
                "clothing",
                "Thermal innerwear, gloves and woollen cap",
                "Trip overlaps the cold months",
            )
        )

    # Connectivity
    if facts.network_quality in ("limited", "none"):
        reason = "Mobile signal is expected to be weak or absent (indicative)"
        add(RuleItem("packing", "electronics", "Download offline maps before you leave", reason))
        add(RuleItem("packing", "safety", "Share your itinerary with someone at home", reason))
        add(RuleItem("packing", "documents", "Printed copies of bookings and permits", reason))
    elif facts.network_quality == "unknown":
        reason = "Mobile coverage here is not verified"
        add(RuleItem("packing", "electronics", "Download offline maps before you leave", reason))
        add(RuleItem("packing", "safety", "Share your itinerary with someone at home", reason))

    # Activities
    if interests & {"trekking", "adventure"}:
        add(
            RuleItem(
                "packing", "gear", "Trekking shoes with good grip", "Selected trekking/adventure"
            )
        )
        add(RuleItem("packing", "gear", "Daypack (20–30 L)", "Selected trekking/adventure"))
        add(
            RuleItem("packing", "gear", "Headlamp + spare batteries", "Selected trekking/adventure")
        )
        add(
            RuleItem(
                "packing",
                "health",
                "Water purification tablets or filter",
                "Selected trekking/adventure",
            )
        )
    if interests & {"religious_sites", "culture"}:
        add(
            RuleItem(
                "packing",
                "clothing",
                "Modest clothing covering shoulders and knees",
                "Selected religious sites / culture",
            )
        )
        add(
            RuleItem(
                "packing",
                "clothing",
                "Socks for places where footwear is removed",
                "Selected religious sites / culture",
            )
        )
    if "photography" in interests:
        add(
            RuleItem(
                "packing",
                "electronics",
                "Spare camera batteries and memory cards",
                "Selected photography",
            )
        )
    return items


def build_permit_items(decision: PermitDecision) -> list[RuleItem]:
    """Permit and document items come only from the curated permit decision."""
    items = [
        RuleItem(
            "document",
            "identity",
            "Government photo ID (original + photocopies)",
            "Needed for check-ins and any permit checks",
            "curated",
        ),
    ]
    name = decision.permit_name or "permit"
    if decision.status in ("required", "conditional"):
        verb = "Apply for" if decision.status == "required" else "Check whether you need"
        where = f" at {decision.official_url}" if decision.official_url else ""
        items.append(
            RuleItem("permit", "permit", f"{verb} {name}{where}", decision.explanation, "curated")
        )
        items.append(
            RuleItem(
                "permit",
                "permit",
                f"Carry printed + digital copies of your {name}",
                "Permits can be checked on the way",
                "curated",
            )
        )
        if decision.documents:
            items.append(
                RuleItem(
                    "document",
                    "permit documents",
                    decision.documents,
                    f"Listed for the {name} application",
                    "curated",
                )
            )
    else:
        authority = decision.issuing_authority or "the district administration"
        items.append(
            RuleItem(
                "permit",
                "permit",
                f"Confirm permit requirement with {authority}",
                decision.explanation,
                "curated",
            )
        )
    return items
