"""Curated permit resolution. Absent, expired, unreviewed or conflicting evidence never
becomes "not_required"."""

from dataclasses import dataclass, field
from datetime import date

from sqlalchemy import select
from sqlalchemy.orm import Session

from app.db.models import PermitRule, Source

# Decision statuses shown to users.
# required / conditional / not_required come only from an approved, in-effect, unambiguous rule.
# needs_confirmation: a rule exists but is unreviewed or sources conflict.
# unknown: no rule for this destination + traveller category.


@dataclass
class PermitDecision:
    status: str
    explanation: str
    traveller_category: str
    permit_name: str | None = None
    issuing_authority: str | None = None
    documents: str | None = None
    steps: str | None = None
    fee_note: str | None = None
    official_url: str | None = None
    source_title: str | None = None
    source_url: str | None = None
    verified_at: date | None = None
    rule_ids: list[str] = field(default_factory=list)


def _in_effect(rule: PermitRule, on: date) -> bool:
    if rule.effective_from and rule.effective_from > on:
        return False
    if rule.effective_to and rule.effective_to < on:
        return False
    return True


def decide(rules: list[PermitRule], sources: dict[str, Source], category: str, on: date):
    """Pure decision function so it can be tested without a database."""
    matching = [r for r in rules if r.traveller_category == category and _in_effect(r, on)]
    if not matching:
        return PermitDecision(
            status="unknown",
            traveller_category=category,
            explanation=(
                "Yatri has no verified permit information for this destination and traveller "
                "type. This does NOT mean no permit is needed — verify with the issuing "
                "authority or district administration before you travel."
            ),
        )

    statuses = {r.requirement_status for r in matching}
    primary = matching[0]
    src = sources.get(primary.source_id)
    base = dict(
        traveller_category=category,
        permit_name=primary.permit_name,
        issuing_authority=primary.issuing_authority,
        documents=primary.documents_summary,
        steps=primary.steps_summary,
        fee_note=primary.fee_note,
        official_url=primary.official_url,
        source_title=src.title if src else None,
        source_url=src.url if src else None,
        verified_at=primary.verified_at,
        rule_ids=[r.id for r in matching],
    )

    if len(statuses) > 1:
        return PermitDecision(
            status="needs_confirmation",
            explanation=(
                "Official sources disagree for this traveller type. Confirm with the issuing "
                "authority before you travel."
            ),
            **base,
        )
    if any(r.review_status != "approved" for r in matching) or primary.verified_at is None:
        return PermitDecision(
            status="needs_confirmation",
            explanation=(
                "Permit information for this destination is still being verified. Treat it as "
                "unconfirmed and check with the issuing authority before you travel."
            ),
            **base,
        )

    status = primary.requirement_status
    explanation = {
        "required": "A permit is required for this destination and traveller type.",
        "conditional": "A permit may be required depending on your route or circumstances.",
        "not_required": "Official sources reviewed say no permit is required for this "
        "traveller type. Rules can change — check before you travel.",
        "unknown": "Permit requirement is unknown — verify with the issuing authority.",
    }[status]
    return PermitDecision(status=status, explanation=explanation, **base)


def resolve_permit(
    db: Session, destination_id: str, traveller_category: str, on: date
) -> PermitDecision:
    rules = list(
        db.scalars(
            select(PermitRule)
            .where(PermitRule.destination_id == destination_id)
            .order_by(PermitRule.id)
        )
    )
    source_ids = {r.source_id for r in rules}
    sources = (
        {s.id: s for s in db.scalars(select(Source).where(Source.id.in_(source_ids)))}
        if source_ids
        else {}
    )
    return decide(rules, sources, traveller_category, on)
