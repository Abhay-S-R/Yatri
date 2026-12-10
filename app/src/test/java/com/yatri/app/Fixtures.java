package com.yatri.app;

/** Response bodies shaped like the FastAPI backend's. */
public final class Fixtures {
    private Fixtures() {}

    public static final String PERMIT = "{\"status\":\"required\",\"explanation\":\"ILP needed\","
            + "\"traveller_category\":\"domestic_indian\",\"permit_name\":\"Inner Line Permit\","
            + "\"issuing_authority\":\"Govt of Arunachal Pradesh\",\"documents\":\"Photo ID\","
            + "\"steps\":\"Apply online\",\"fee_note\":null,\"official_url\":\"https://eilp.arunachal.gov.in\","
            + "\"source_title\":\"eILP portal\",\"source_url\":\"https://eilp.arunachal.gov.in\","
            + "\"verified_at\":\"2026-11-01\"}";

    public static final String TRIP = "{\"id\":\"t1\",\"destination\":{\"id\":\"ziro\",\"name\":\"Ziro\","
            + "\"state\":\"Arunachal Pradesh\"},\"start_date\":\"2027-01-10\",\"end_date\":\"2027-01-11\","
            + "\"summary\":\"Two days in Ziro\",\"created_at\":\"2026-12-01T10:00:00Z\","
            + "\"updated_at\":\"2026-12-01T10:00:00Z\",\"budget_inr\":20000,\"group_type\":\"solo\","
            + "\"pace\":\"relaxed\",\"interests\":[\"nature\",\"culture\"],\"traveller_category\":\"domestic_indian\","
            + "\"estimated_budget_inr\":null,\"estimate_label\":\"AI estimate — not verified\","
            + "\"warnings\":[\"Carry cash\"],\"generated_by\":\"mock\",\"permit\":" + PERMIT + ","
            + "\"days\":[{\"day_no\":1,\"date\":\"2027-01-10\",\"base\":\"Hapoli\",\"travel_note\":null,"
            + "\"activities\":[{\"time_of_day\":\"morning\",\"title\":\"Walk\",\"description\":\"Paddy fields\","
            + "\"est_duration_hours\":2.5,\"est_cost_inr\":null}]},"
            + "{\"day_no\":2,\"date\":\"2027-01-11\",\"base\":null,\"travel_note\":\"Drive out\",\"activities\":[]}],"
            + "\"checklist\":[{\"id\":\"c1\",\"kind\":\"packing\",\"category\":\"clothing\",\"label\":\"Warm jacket\","
            + "\"reason\":\"Cold nights\",\"checked\":false,\"source_kind\":\"rule\"},"
            + "{\"id\":\"c2\",\"kind\":\"permit\",\"category\":\"permit\",\"label\":\"Inner Line Permit\","
            + "\"reason\":null,\"checked\":true,\"source_kind\":\"curated\"},"
            + "{\"id\":\"c3\",\"kind\":\"packing\",\"category\":\"custom\",\"label\":\"Binoculars\","
            + "\"reason\":null,\"checked\":false,\"source_kind\":\"user\"}]}";

    public static final String PACK = "{\"pack_version\":1,\"generated_at\":\"2026-12-02T08:00:00Z\","
            + "\"trip\":" + TRIP + ",\"destination\":{\"id\":\"ziro\",\"name\":\"Ziro\","
            + "\"state\":\"Arunachal Pradesh\",\"district\":\"Lower Subansiri\",\"altitude_m\":1500,"
            + "\"how_to_reach\":\"Via Naharlagun\",\"road_access_note\":null,\"network_note\":\"Patchy\","
            + "\"nearest_hospital_note\":null,\"nearest_atm_note\":\"Hapoli\",\"emergency_number\":\"112\","
            + "\"seed_version\":\"v1\"}}";
}
