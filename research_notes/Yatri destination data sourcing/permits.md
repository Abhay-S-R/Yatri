# Permit and entry-rule data

## Which primary sources should Yatri use for permit requirements?

### Takeaway

Use the current permit portal and notifications of the responsible state/UT authority for the actual application instructions, and the Ministry of Home Affairs (MHA) for central Protected/Restricted Area rules affecting foreign nationals. Store a sourced, dated summary and link users out to the official application service. Do not decide that a permit is unnecessary just because one portal or search result is silent.

### Cited Findings

- Arunachal Pradesh's eILP portal describes ILP as a government-issued document for travel into a protected/restricted area and identifies the Department of Information Technology and Communication, Government of Arunachal Pradesh, as the portal owner: [Arunachal Pradesh eILP portal](https://eilp.arunachal.gov.in/).
- The Arunachal Pradesh e-governance service catalog says ILP issuance is a regulatory service administered by the district administration and lists in-person, online, and kiosk application modes: [Arunachal Pradesh e-Service description](https://eservice.arunachal.gov.in/getServiceDesc.html?serviceId=15680002).
- Arunachal Pradesh has a 2026 Inner Line Permit guideline notification in its Extraordinary Gazette. The gazette includes permit fields such as holder, permit type, validity dates, allowed areas, issue date, and issuing authority: [Arunachal Pradesh Gazette, ILP Guidelines 2026](https://printing.arunachal.gov.in/uploads/pdf/69fd9724679ee_1778226980.pdf).
- Nagaland's official ILP portal has current online application categories, an application checklist, fees/payment, status, document re-upload, renewal, and permit download services: [Nagaland ILP portal](https://ilp.nagaland.gov.in/). Its FAQ describes ILP as required for non-indigenous persons, including Indian and foreign visitors, and directs applicants to the state portal or district Deputy Commissioner: [Nagaland ILP FAQ](https://ilp.nagaland.gov.in/index.php/faq).
- Nagaland's Department of Information Technology & Communication says ILP applications became fully online from 1 January 2025 and lists foreign and domestic tourists among the portal's application categories: [Nagaland DITC: Online ILP](https://ditc.nagaland.gov.in/project/online-inner-line-permit-ilp).
- There is a material conflict among government pages: the Nagaland Police ILP information page says foreign visitors generally do not need permits (with stated exceptions), while the newer Nagaland ILP portal FAQ and current portal categories include foreign tourists. Do not encode the foreign-national rule from the older police page without written confirmation from the state ILP authority: [Nagaland Police ILP information](https://police.nagaland.gov.in/ilp-information/), [Nagaland ILP FAQ](https://ilp.nagaland.gov.in/index.php/faq), [Nagaland DITC portal description](https://ditc.nagaland.gov.in/project/online-inner-line-permit-ilp).
- Mizoram's government ILP portal identifies non-indigenous persons as the general applicant class and lists exceptions, including indigenous persons, specified spouses, serving security personnel and serving government personnel: [Mizoram ILP portal](https://ilp.mizoram.gov.in/).
- Mizoram Tourism says domestic visitors generally need an ILP; its page separately describes PAP/registration steps for foreigners and has an “Updated On” date, illustrating the value of keeping both the source and last-checked date: [Mizoram Tourism entry formalities](https://tourism.mizoram.gov.in/page/entry-formality).
- The current MHA Foreigners Order, 2025 states that foreigners require a permit for notified Protected or Restricted Areas, allows some notified areas/routes to open to tourism subject to conditions, and directs permit applications to the designated FRRO portal or the Indian Visa Su-Swagatam app. It also has exceptions and prior-approval conditions, so “foreigner” is not a sufficient single rule category: [MHA Foreigners Order, 2025](https://www.mha.gov.in/sites/default/files/2025-09/4merged_16092025.pdf).
- MHA's PAP/RAP FAQ explains that permits depend on the notified area, competent authority, and nationality/origin; it notes special restrictions for some nationalities/origins and areas: [MHA PAP/RAP FAQ](https://www.mha.gov.in/sites/default/files/FAQs-onPAPandRAP.pdf).
- Lakshadweep Administration maintains a dedicated entry-permit page that links the authorized authorities, instructions, rules, and application portal: [Lakshadweep Entry Permit](https://lakshadweep.gov.in/tourism/entry-permit/). Its tourism information says entry permits are required and that foreign visitors have island-specific limitations: [Lakshadweep places of interest](https://lakshadweep.gov.in/tourism/places-of-interest/).

### Inferences

- For each seed destination, use a source hierarchy: (1) current Gazette/order/notification; (2) responsible state's or UT's permit portal and official department; (3) district administration or police pages for local instructions; (4) MHA for central foreigner PAP/RAP restrictions. Where these disagree, mark the app record “needs confirmation” and contact the issuing authority instead of selecting the easiest interpretation.
- Permit rules should be keyed to a destination or route and a traveller category, not only a state boolean such as `ilp_required`. Sources show differences for non-indigenous Indian residents, foreigners, foreign nationality/origin, work/tourism purpose, specific islands/areas, and validity periods.
- Yatri should display a concise explanation and official application link, not copy a user's permit application into its own system. For this mini-project, do not collect passport, Aadhaar, or permit application documents.
- An explicit “not required” result should require a source that actually supports the conclusion and the traveller category/area tested. Use “unknown—verify locally” when source coverage is absent or contradictory.

### Gaps

- I did not find a single authoritative, machine-readable all-India dataset/API for ILP/PAP/RAP rules, fees, required documents, area restrictions, and traveller eligibility. The reviewed official materials are separate portals, FAQs, orders, and notifications.
- Official sources can conflict or lag one another, as illustrated by the Nagaland foreign-tourist rule. The exact current interpretation needs confirmation from the relevant issuing authority before Yatri makes a definitive claim.

## What permit fields should Yatri collect and how should it maintain them?

### Takeaway

Collect the minimum facts needed to answer “does this traveller need permission for this stop, what must they do, and where is the official process?” Keep eligibility, route/area, evidence, and freshness explicit. This is a small editorial dataset, not an automated permit application service.

### Cited Findings

- Official systems expose decision-relevant details such as applicant category, identity documents/checklists, validity period, issuing authority, application process, status, payment, and allowed area: [Nagaland ILP portal](https://ilp.nagaland.gov.in/), [Arunachal Pradesh ILP Guidelines 2026](https://printing.arunachal.gov.in/uploads/pdf/69fd9724679ee_1778226980.pdf), [Manipur temporary ILP portal](https://manipurilponline.mn.gov.in/forms/temporary-permit-info.aspx).
- Manipur's official ILP portal separates temporary visitor permits from regular and work-related permits, and describes different requirements and validity periods for those categories: [Manipur temporary ILP](https://manipurilponline.mn.gov.in/forms/temporary-permit-info.aspx), [Manipur regular ILP](https://manipurilponline.mn.gov.in/forms/regular-permit-info.aspx), [Manipur ILP portal](https://manipurilponline.mn.gov.in/Index.aspx).
- MHA's 2025 order covers location/area scope, traveller eligibility exceptions, special approval, permit type, and the designated electronic application route: [MHA Foreigners Order, 2025](https://www.mha.gov.in/sites/default/files/2025-09/4merged_16092025.pdf).
- The Nagaland portal publishes application services and checklists, while its DITC page records a transition to fully online applications effective 1 January 2025; this shows application instructions themselves can change: [Nagaland ILP portal](https://ilp.nagaland.gov.in/), [Nagaland DITC project page](https://ditc.nagaland.gov.in/project/online-inner-line-permit-ilp).

### Inferences

- Suggested record fields:
  - `destination_id` and, where necessary, `route_or_area_id` (a state-wide rule is not enough when only some areas/routes are restricted).
  - `requirement_status`: `required`, `not_required`, `conditional`, or `unknown`.
  - `traveller_category`: for example Indian citizen/non-native, foreign national, or a specific exception. Avoid storing an actual passport/national ID number.
  - `purpose`: tourism, work, or other only where it changes the permit.
  - `permit_name`, `issuing_authority`, `official_application_url`, `required_documents_summary`, `application_steps_summary`, `fee_amount` + `currency` only if verified, `validity_summary`, and any restrictions/conditions.
  - `source_url`, `source_title`, `source_kind` (gazette/official portal/department/district page), `effective_from`, `last_verified_at`, `review_due_at`, `verified_by`, and `verification_status`.
- Maintain permit rules as versioned records. When a new notification appears, preserve the old rule with its end date, add the new rule with its effective date, and have the app show the currently effective version. For a student demo, manual versioning in a small admin spreadsheet is enough; a full government feed is not necessary.
- Review each record before every demo/release and set a calendar reminder for a periodic check (for example, quarterly). This cadence is a project recommendation, not an official interval stated by the sources.
- Link directly to the issuing authority's application page and present Yatri's summary as guidance, not the official decision. If facts are stale, contradictory, or not checked, display “verify with the issuing authority” rather than a definitive permit answer.

### Gaps

- The source pages do not publish a common update schedule or stable API contract for permit fees and rules. Yatri must treat source monitoring and manual verification as its own maintenance process.
- I did not establish whether each portal permits automated scraping or reuse of its full page content. Obtain permission or use a documented API before scraping; for this project's small dataset, manually record concise paraphrases and official links.

## How should permit data be procured for the 3–5 destination seed set?

### Takeaway

Choose destinations first, then research each stop from its issuing authority's portal and current orders. Record evidence as you go, have a second person review every permit claim, and keep all unresolved rules out of the “not required” state.

### Cited Findings

- State portals provide application checklists and instructions that should be treated as the authoritative application path, e.g. [Nagaland ILP application checklist](https://ilp.nagaland.gov.in/index.php) and [Arunachal eILP](https://eilp.arunachal.gov.in/).
- Central foreigner restrictions are defined by MHA orders and applications route through FRRO/Indian Visa Su-Swagatam, while state/UT portals handle their own processes: [MHA Foreigners Order, 2025](https://www.mha.gov.in/sites/default/files/2025-09/4merged_16092025.pdf), [Lakshadweep Entry Permit](https://lakshadweep.gov.in/tourism/entry-permit/).
- Some permit portals request highly sensitive data (Manipur's form, for example, requests identifying information and details about stay and purpose). Yatri's destination guide only needs to summarize public requirements and link outward: [Manipur Temporary ILP application form](https://manipurilponline.mn.gov.in/forms/temporary.aspx).

### Inferences

1. Select 3–5 specific destinations and their supported traveller group (recommend starting with domestic Indian tourists). Include at most one permit-heavy state in the first version so the guide can demonstrate a positive “permit required” case without covering every nationality.
2. For each destination, identify the exact area/route, relevant district/state, and whether any separate local/protected-area permit exists; use the state/district authority's current official page and Gazette/notification.
3. Transcribe only fields the app needs. Keep a short paraphrase, source URL, retrieval date, effective date if stated, and any conflicting source in the research sheet. Do not copy personal application forms or collect applicants' identity documents.
4. Verify any permit requirement and any “not required” claim against a second official source or direct written/phone confirmation from the issuing authority. Record the reviewer and confirmation date.
5. Load approved rows into the database. The API should return the rule plus source link and `last_verified_at`; the mobile app should display those next to the permit result.
6. Recheck before every demo/release, and when a state portal/notification announces a change. Keep superseded values for audit and to avoid silently rewriting historical rules.
7. If no primary source answers the exact destination/traveller case, mark it unknown and omit a definitive claim from the demo.

### Gaps

- The final destination shortlist was not specified, so this research cannot identify the correct permit authority or required permit category for each selected stop. That requires destination-level research after the shortlist is chosen.
- Some government pages are dynamic or give high-level summaries rather than all conditions, and no general permit-data API was located. The team may need to contact the issuing authority for ambiguous cases.
