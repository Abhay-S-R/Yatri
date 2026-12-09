# Culture and safety content sources

## Where should destination overviews, culture cards, and festival information come from?

### Takeaway

Use official tourism and heritage sources to discover and cross-check destination facts, but write short original summaries and retain links to sources. For living culture and etiquette, include community participation in review; an official listing alone does not authorize the app to reproduce content or speak for a community.

### Cited Findings

- Incredible India is the Government of India's tourism portal, managed by the Ministry of Tourism. Its destination pages include descriptions, attractions, and suggested experiences; its navigation also surfaces festivals/events, rural tourism, people/culture, and crafts. [Incredible India FAQs](https://www.incredibleindia.gov.in/en/faqs)
- The Ministry of Tourism's terms state that content on Incredible India's platforms is subject to copyright and other intellectual-property rights; reproducing, distributing, modifying, or making derivative works from the content requires authorization unless otherwise authorized by law. The terms list `dg-tourism@nic.in` for authorization requests. [Incredible India Terms of Use](https://www.incredibleindia.gov.in/en/terms-of-use)
- The Ministry's Content Hub says its assets come from multiple organizations, including the Ministry of Tourism, Ministry of Culture, and Archaeological Survey of India, and that rights remain with the respective organizations. It also warns against unauthorized reproduction/distribution of assets. [Incredible India Content Hub](https://www.incredibleindia.gov.in/en/content-hub)
- ASI publishes site-specific conduct and access information for protected monuments. Its FAQ prohibits acts that damage monuments, says customary practices at monuments should not be violated, and gives photography/filming conditions. This supports sourcing site rules from the responsible site/heritage authority rather than generalizing one etiquette rule to all religious or cultural sites. [Archaeological Survey of India FAQ](https://asi.nic.in/hq/faq/)
- UNESCO's Intangible Cultural Heritage ethical principles say communities should have the primary role in safeguarding their heritage, and interactions should involve transparent collaboration, consultation, and free, prior, sustained, and informed consent. UNESCO also says communities' customary rules that may limit public access should be respected. [UNESCO Ethical Principles](https://ich.unesco.org/en/sustainable-development-and-ich-00866)
- UNESCO warns that intangible heritage is living and continuously recreated; it should not be treated as static or judged externally. Its principles call for attention to misrepresentation, decontextualization, commodification, and the impact of documentation or promotion. [UNESCO background on ethical principles](https://ich.unesco.org/en/background-of-the-ethical-principles-00867)

### Inferences

- Use Incredible India, state tourism departments, district portals, ASI, park/site authorities, and UNESCO inventories as discovery and fact-checking sources. Store citations and paraphrase instead of copying their text, unless the specific asset/license expressly allows reuse or permission is obtained.
- For each culture card, capture the source, publication/update date if shown, the date Yatri reviewed it, and a reviewer note. Ask a local cultural organization, practitioner, guide, or community contact to review etiquette and community descriptions where feasible.
- Keep culture cards to public, visitor-relevant material: basic public site etiquette, public festival dates, and widely published food descriptions. Do not expose sacred/private sites, restricted access practices, locations of vulnerable communities, or sensitive ritual knowledge without permission.
- A source page being official, publicly accessible, or listed by UNESCO is not by itself permission to copy its prose, images, or cultural material into Yatri.

### Gaps

- The exact license/permission terms for individual state tourism pages, district PDFs, and particular photographs must be checked per asset; no blanket reuse permission was found.
- Community review contacts will differ by the chosen destination; identify them only after the initial destinations are selected.

## Where should public emergency and visitor-safety guidance come from?

### Takeaway

Use the Ministry of Home Affairs for the nationwide emergency number and use the relevant state, district, police, health, disaster-management, park, or monument authority for local details. Treat safety content as dated, source-backed guidance, not as a guarantee that a service is reachable or that conditions are safe.

### Cited Findings

- The Ministry of Home Affairs describes ERSS-112 as India's nationwide unified emergency-response system. It is state-centric and accepts distress calls through multiple channels; actionable calls are routed to the relevant police, health, fire, disaster, women, children, or railway dispatcher. [MHA Emergency Response Support System](https://www.mha.gov.in/emergency-response-support-system-erss)
- India.gov.in's emergency directory lists 112 as the integrated ERSS number, 102 as National Ambulance Service, 100 as Police, and 101 as Fire. The directory is useful as a cross-check, but Yatri should prefer current MHA/state authority sources when maintaining numbers. [India.gov.in Helpline Directory](https://www.india.gov.in/directory/helpline)
- ASI's protected-monument FAQ lists site conduct requirements and photography restrictions, showing why site-specific visitor guidance should be linked to the responsible authority and checked at the site level. [ASI FAQ](https://asi.nic.in/hq/faq/)

### Inferences

- For district contacts, check the official district administration website, district disaster-management plan, state police/health department, and official park or site operator. Record whether a number is national, state, or district-specific and when it was last confirmed.
- For a mini-project, include 112 as the national emergency number and only include a local contact if an official authority publishes it and the team has rechecked it. Do not invent local contacts or treat a stale directory entry as verified.
- Clearly label the app's content as information for preparation. Show the source and verification date, advise users to confirm current instructions, and avoid claiming that an offline SOS message automatically reaches responders.

### Gaps

- No selected destination set was provided, so no district-specific emergency or health numbers were verified in this research task.
- Official sources do not establish that a contact number is staffed 24/7 or reachable from every remote area; these operational details need local confirmation.

## What fields and collection workflow fit a 3–5 destination student project?

### Takeaway

Build a small, human-curated source register rather than trying to scrape or aggregate broad travel content. Store compact facts and provenance, publish original summaries with links, and make uncertainty visible.

### Cited Findings

- The Incredible India FAQ describes official destination discovery, regional and interest filters, itineraries, festival/event details, rural-tourism pages, emergency-number pages, and destination/visitor information. These sections can seed a research checklist for Yatri's fields, though they should not be copied wholesale. [Incredible India FAQs](https://www.incredibleindia.gov.in/en/faqs)
- Incredible India's terms explain that platform material is protected and that reuse/reproduction generally needs authorization. This makes a source-and-permission register important even for a student demo. [Incredible India Terms of Use](https://www.incredibleindia.gov.in/en/terms-of-use)
- UNESCO's principles support consultation and consent when documenting or promoting living heritage; the community should have a primary role and customary access restrictions should be respected. [UNESCO Ethical Principles](https://ich.unesco.org/en/sustainable-development-and-ich-00866)
- MHA identifies 112 as a unified national system with state/UT public-safety answering points, which supports storing the national contact separately from local authority contacts. [MHA ERSS](https://www.mha.gov.in/emergency-response-support-system-erss)

### Inferences

Suggested fields for a compact destination-content record:

| Record | Minimum fields |
|---|---|
| Destination | `id`, name, state, district, coordinates, altitude (if sourced), one-paragraph original overview, how-to-reach summary, best months, monsoon months, road/access note |
| Culture card | `destination_id`, topic/type, short original text, source title/URL, source date if visible, review date, reviewer, permission/consent note when relevant, sensitivity/public-access status |
| Safety contact | destination/district, authority, service type, phone/URL, jurisdiction, source URL, last-confirmed date, confirmation method, confidence/status |
| Source register | URL, publisher/authority, material used, license/terms checked, permission needed/obtained, checked-on date, attribution text |

Suggested workflow:

1. Select 3–5 destinations with a mix of terrain and permit complexity; write the exact questions users need answered for each.
2. For each fact, search first for the responsible authority: Ministry/state tourism, district administration, permit authority, park/monument authority, police/health/disaster authority, or the community organization itself.
3. Save the source URL and evidence, record the source's update date if available, and record your own access/review date. Do not use an unattributed blog as the only source for a permit, emergency number, or restriction.
4. Check the source's terms before copying text, images, maps, or logos. Write an original short summary and link back; request permission for protected assets. Keep proof of permission or license details with the source record.
5. For community descriptions and etiquette, consult a local reviewer or community-authored source. Ask permission before including non-public knowledge or restricted places; omit material when consent/access status is unclear.
6. Mark each field `verified`, `needs_review`, `unknown`, or `verify_locally`; do not convert missing information into “no permit,” “no risk,” or “no network.”
7. Recheck permit and emergency fields immediately before a demo. For an ongoing app, assign owners and a review cadence; the reviewed sources did not specify a universal safe cadence, so choose one based on field volatility and clearly display review dates.

### Gaps

- Specific source URLs, local cultural reviewers, and the renewal cadence should be established after the 3–5 seed destinations are chosen.
- The reviewed official tourism portal's public terms do not grant a blanket license to copy its content. Permission and any separate third-party rights (for example, images or embedded maps) need asset-by-asset review.
