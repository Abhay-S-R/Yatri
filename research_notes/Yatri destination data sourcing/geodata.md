# Geographic and operational destination data

## How should Yatri procure coordinates, altitude, seasonality, access, and nearby services?

### Takeaway

For a 3–5 destination student demo, use a small manually curated dataset: authoritative tourism/administration sources for destination and seasonal claims, OpenStreetMap (OSM) as an attributed source for candidate coordinates and POIs, and an elevation model only as a cross-check. There is no single reliable feed covering road status, ATMs, fuel, hospitals, and connectivity for every remote destination; unknown or stale facts should remain unknown rather than being inferred.

### Cited Findings

- Survey of India describes itself as India's national survey and mapping organization, publishes Open Series Maps for public use, and has a pricing/licensing process for digital map products. Its Open Series Maps are not automatically equivalent to an unrestricted digital-data license. [Survey of India: publications](https://surveyofindia.gov.in/pages/publications), [Survey of India: digital data pricing](https://surveyofindia.gov.in/pages/pricing-of-digital-data)
- India's geospatial guidelines say there is generally no prior approval/license requirement for collection, generation, storage, publication, and updating of geospatial data within India, subject to the stated exceptions and applicable rules. This does not itself grant reuse rights for third-party datasets. [Survey of India: geospatial guidelines](https://onlinemaps.surveyofindia.gov.in/GeospatialGuidelines.aspx)
- OSM data is licensed under the Open Data Commons Open Database License (ODbL). Reuse requires attribution to OpenStreetMap and its contributors; adapted database use may also carry share-alike obligations. [OpenStreetMap copyright and license](https://www.openstreetmap.org/copyright), [OSM Foundation attribution guidelines](https://osmfoundation.org/wiki/Licence/Attribution_Guidelines)
- The public OSM Nominatim geocoder has a maximum of one request per second, requires an identifying User-Agent or Referer, discourages recurring/bulk geocoding, and forbids using it for autocomplete. It recommends caching and being able to switch services. [Nominatim usage policy](https://operations.osmfoundation.org/policies/nominatim/)
- NASA's SRTM Global 1 arc-second dataset is approximately 30 m resolution; USGS provides SRTM downloads through EarthExplorer and AppEEARS. It can provide terrain elevation samples but does not establish the official elevation of a named village or facility. [NASA SRTM dataset](https://data.nasa.gov/dataset/nasa-shuttle-radar-topography-mission-global-1-arc-second-v003-e47e1), [USGS global elevation data](https://www.usgs.gov/faqs/where-can-i-get-global-elevation-data)
- IMD exposes district-wise rainfall and forecast references, rainfall maps, and a data-supply process for historical meteorological data and climate normals. Some meteorological data requests may require using the Data Supply Portal and checking availability/tariffs. [IMD API reference](https://api.imd.gov.in/public/api_reference.html), [IMD meteorological data supply example](https://mausam.imd.gov.in/thiruvananthapuram/Datasupply.php)
- The Open Government Data Platform's National Hospital Directory catalog provides hospital locations, categories, contacts, and geocodes. It lists a monthly-updated facility resource and shows an update date of August 11, 2026, but a directory entry does not prove a facility is open, reachable, or capable of handling an emergency. [data.gov.in: National Hospital Directory](https://data.gov.in/catalog/hospital-directory-national-health-portal)

### Inferences

- Use official state tourism, district administration, park/forest, and road agency pages for descriptive claims and seasonal closures. Treat road conditions as dated advisory data, not a permanent destination attribute.
- Use OSM as a candidate finder for roads, fuel, ATMs, and public facilities, then verify the few entries shown in the demo against a current operator, facility, district, or local source. Rural POI completeness and opening hours may be uneven; a missing OSM feature is not proof the service does not exist.
- For altitude, capture the destination's published elevation when an official source provides one. Otherwise sample a DEM at the named-place coordinate, label it approximate, record product/resolution/date, and cross-check where the value drives a safety warning.
- Store fields such as `source_url`, `source_name`, `retrieved_at`, `verified_at`, `verified_by`, `confidence`, and `notes` alongside facts. Store the effective date and applicable traveller category for permits and operational notices.
- Avoid copying Survey of India digital maps into a redistributed app dataset without checking the applicable product license. A small coordinate value and a licensed map product are different things.

### Gaps

- No unified authoritative public API was identified for remote-area ATM, fuel, road-closure, and facility status across India.
- A globally useful terrain model can provide approximate elevation, but this research did not establish a single government API for official elevation of every destination or named settlement.
- IMD climate-data availability, pricing, and station coverage vary by requested data and station; check the portal for each chosen destination before relying on it.

## How should Yatri source emergency contacts, hospital details, and mobile coverage?

### Takeaway

Use national emergency number 112 as a static fallback. Curate district and facility contacts only from government/official records and verify them before every demo release. For network notes, show operator-specific coverage evidence as indicative and dated; no source justifies promising service at a particular campsite or road segment.

### Cited Findings

- The Ministry of Home Affairs describes ERSS-112 as India's unified emergency number for emergencies; state/UT Public Safety Answering Points receive requests and dispatch the relevant police, health, fire, disaster, and other responses. [MHA: ERSS](https://www.mha.gov.in/emergency-response-support-system-erss)
- The National Portal of India lists 112 as the integrated ERSS helpline for police, fire/rescue, health, and related emergency services. [India.gov.in helpline directory](https://www.india.gov.in/directory/helpline)
- data.gov.in's National Hospital Directory exposes facility contact and location data but notes blank values may mean “not available.” Its catalog also indicates periodic/monthly updating, so each contact still needs checking. [data.gov.in: National Hospital Directory](https://data.gov.in/catalog/hospital-directory-national-health-portal)
- TRAI says telecom providers publish geospatial coverage maps and links to provider maps; its Network Anubhav/MySpeed map is based on user-submitted network tests and is an indicative sample-based view, not a comprehensive assessment of network quality. [TRAI provider coverage-map notice](https://www.trai.gov.in/notifications/press-release/press-release-telecom-service-providers-published-mobile-network), [TRAI Network Anubhav map notes](https://anubhav.trai.gov.in/citizen/my-speed/network-map)

### Inferences

- Store `112` as a country-level fallback in the app, and separately maintain optional district/state contacts with an authority/source, exact scope, checked date, and a “call 112 if this fails” presentation.
- For the nearest hospital, verify the facility name, phone, coordinates, and whether it is an emergency-capable hospital. Avoid claims such as “nearest emergency hospital” unless capability and distance have been checked. Show the last checked date.
- For a remote destination's connectivity, check each relevant provider's official coverage map and, if useful, the TRAI crowd-tested map. Store provider, technology, approximate area, source URL, map date, and a caveat that terrain, buildings, device, and actual conditions can change service.
- If the team can field-test a route, collect volunteer observations with consent (operator, approximate location, time, network/voice/data result) and label them as user observations, not guaranteed coverage.
- Do not scrape or republish coverage map imagery unless the provider's use terms permit it. Linking to the provider map or recording a restrained qualitative observation is safer for a student demo.

### Gaps

- The researched official sources do not expose a single machine-readable feed of validated, destination-specific police/ambulance contacts and emergency capability for each nearby hospital.
- Coverage-map access is available, but this research did not establish a uniform downloadable API or reuse license for all provider maps.

## What forecast data and reuse rules apply to optional or derived data?

### Takeaway

Live weather is outside Yatri's six-feature core scope. If added later, treat forecast as time-bounded third-party data and provide attribution; for trips beyond the forecast window, use seasonal guidance rather than presenting a forecast. Keep data provenance and license metadata in the database and UI.

### Cited Findings

- Open-Meteo defaults to a seven-day forecast and supports up to 16 days in its Weather Forecast API. The standard API's free tier is limited to non-commercial use; the terms require acceptance of CC BY 4.0 for free use, and the provider disclaims guarantees of completeness and uninterrupted availability. [Open-Meteo Forecast API](https://open-meteo.com/en/docs), [Open-Meteo terms](https://open-meteo.com/en/terms)
- Open-Meteo says CC BY 4.0 attribution is required for its API data, including appropriate credit, a link to the license, and an indication if changes were made. [Open-Meteo license](https://open-meteo.com/en/license)
- OSM requires attribution and makes its database available under ODbL; OSM Foundation guidance explains attribution for publicly used outputs. [OpenStreetMap copyright and license](https://www.openstreetmap.org/copyright), [OSM Foundation attribution guidelines](https://osmfoundation.org/wiki/Licence/Attribution_Guidelines)
- Survey of India distinguishes public Open Series Map products and licensed digital data; its published pricing/license categories include internet/publishing use, among others. [Survey of India: digital data pricing](https://surveyofindia.gov.in/pages/pricing-of-digital-data)

### Inferences

- For an educational prototype, choose sources whose license terms explicitly allow the intended use, preserve attribution in the app and repository, and avoid treating a public webpage as an open dataset by default.
- Do not ingest whole tourism or operator websites into the app. Extract only the facts needed, cite/link the source, respect site terms, and obtain permission where reuse rights are unclear—especially for photographs and substantial text.
- Keep a small source ledger so the team can show where every factual destination value came from and when it was last checked.

### Gaps

- This research did not review the license terms of any specific tourism department page, local business, or individual image; check each selected source separately before redistribution.
- Forecast availability is limited in lead time and is not a substitute for official warnings, terrain-specific local advice, or safety decisions.

## Recommended procurement workflow for a 3–5 destination seed set

1. Select 3–5 destinations that the team can research deeply and demonstrate realistically. For each, define the place boundary (village, trailhead, park, or district) and an approximate map point.
2. Create a spreadsheet with one row per fact, not one untraceable paragraph per destination. Include the value, units, source URL/title, retrieval date, verification date, person checking it, confidence/status, and notes.
3. Collect destination overview/season/how-to-reach from state tourism, district administration, park/forest authorities, or other relevant official public sources. Record the source's own wording/date, then summarize in original wording.
4. Research permits separately by destination and traveller category (e.g. Indian citizen from another state, foreign national, protected-area/park visitor). Start at the official permit application portal or state/district order; capture required docs, fee only if present, step/link, authority, and last checked. If scope is unclear, store “verify locally,” not “none.”
5. Find coordinate candidates from OSM or a government map. Check that the coordinate is for the actual destination access point, not the district centroid. Apply map-data attribution/license requirements if storing or displaying OSM-derived data.
6. Add practical services from government facility directories and carefully selected OSM records. For each hospital/ATM/fuel point shown, verify coordinates and contact/status with the provider, district source, or direct confirmation; record what remains unverified.
7. Check operator coverage maps around the actual destination and route, not only the nearby town. Save a dated qualitative summary with an uncertainty warning; optionally gather consent-based field tests.
8. Write culture cards from public tourism or heritage sources and have a local person, community organization, or knowledgeable reviewer check tone and sensitive details. Do not include sacred/restricted information just because it is searchable.
9. Do a second-person review of all permits, emergency contacts, altitude-triggering warnings, and any safety-related claim. If a fact cannot be confirmed, omit it or mark it as uncertain.
10. Freeze the seed data for the demo, keep source links visible in a “Sources / last checked” panel, and schedule a review before the next public demo. This is a practical student-team recommendation, not an official government refresh interval.
