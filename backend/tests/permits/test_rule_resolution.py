from datetime import date

from app.db.models import PermitRule, Source
from app.services.permits import decide

SRC = {
    "s": Source(
        id="s",
        publisher="p",
        title="t",
        url="https://gov.example",
        source_type="x",
        retrieved_at=date(2026, 1, 1),
    )
}
ON = date(2027, 1, 15)


def rule(
    status,
    review="approved",
    cat="domestic_indian",
    frm=None,
    to=None,
    rid="r1",
    verified=date(2026, 12, 1),
):
    return PermitRule(
        id=rid,
        destination_id="d",
        traveller_category=cat,
        requirement_status=status,
        review_status=review,
        source_id="s",
        effective_from=frm,
        effective_to=to,
        verified_at=verified,
        permit_name="ILP",
        official_url="https://gov.example/apply",
    )


def test_required():
    d = decide([rule("required")], SRC, "domestic_indian", ON)
    assert d.status == "required"
    assert d.official_url and d.source_url and d.verified_at


def test_conditional():
    assert decide([rule("conditional")], SRC, "domestic_indian", ON).status == "conditional"


def test_explicit_not_required_needs_approved_rule():
    assert decide([rule("not_required")], SRC, "domestic_indian", ON).status == "not_required"
    unreviewed = decide([rule("not_required", review="needs_review")], SRC, "domestic_indian", ON)
    assert unreviewed.status == "needs_confirmation"


def test_not_required_without_verification_date_is_not_trusted():
    d = decide([rule("not_required", verified=None)], SRC, "domestic_indian", ON)
    assert d.status == "needs_confirmation"


def test_no_rule_is_unknown():
    d = decide([], SRC, "domestic_indian", ON)
    assert d.status == "unknown"
    assert "does not mean no permit" in d.explanation.lower()


def test_other_category_does_not_apply():
    d = decide([rule("not_required", cat="foreign_national")], SRC, "domestic_indian", ON)
    assert d.status == "unknown"


def test_expired_rule_ignored():
    d = decide([rule("not_required", to=date(2026, 12, 31))], SRC, "domestic_indian", ON)
    assert d.status == "unknown"


def test_future_rule_ignored():
    d = decide([rule("required", frm=date(2027, 6, 1))], SRC, "domestic_indian", ON)
    assert d.status == "unknown"


def test_conflicting_sources():
    rules = [rule("required", rid="a"), rule("not_required", rid="b")]
    assert decide(rules, SRC, "domestic_indian", ON).status == "needs_confirmation"
