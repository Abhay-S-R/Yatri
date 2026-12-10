package com.yatri.app.model;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class DestinationDetail extends DestinationSummary {
    public String accessPoint;
    public String altitudeNote;
    public String howToReach;
    public List<Integer> monsoonMonths;
    public List<Integer> winterMonths;
    public String roadAccessNote;
    public String networkNote;
    public String nearestAtmNote;
    public String nearestFuelNote;
    public String nearestHospitalNote;
    public String emergencyNumber;
    public String seedVersion;
    public PermitDecision permit;
    public List<CultureCard> cultureCards = new ArrayList<>();
    /** Unique sources backing this destination's facts, in order. */
    public List<SourceRef> sources = new ArrayList<>();

    public static DestinationDetail fromJson(JSONObject o) throws JSONException {
        DestinationDetail d = new DestinationDetail();
        d.readSummary(o);
        d.accessPoint = Json.str(o, "access_point");
        d.altitudeNote = Json.str(o, "altitude_note");
        d.howToReach = Json.str(o, "how_to_reach");
        d.monsoonMonths = Json.intList(o, "monsoon_months");
        d.winterMonths = Json.intList(o, "winter_months");
        d.roadAccessNote = Json.str(o, "road_access_note");
        d.networkNote = Json.str(o, "network_note");
        d.nearestAtmNote = Json.str(o, "nearest_atm_note");
        d.nearestFuelNote = Json.str(o, "nearest_fuel_note");
        d.nearestHospitalNote = Json.str(o, "nearest_hospital_note");
        d.emergencyNumber = Json.str(o, "emergency_number");
        d.seedVersion = Json.str(o, "seed_version");
        d.permit = PermitDecision.fromJson(Json.obj(o, "permit"));
        JSONArray cards = Json.arr(o, "culture_cards");
        if (cards != null) {
            for (int i = 0; i < cards.length(); i++) {
                d.cultureCards.add(CultureCard.fromJson(cards.getJSONObject(i)));
            }
        }
        JSONArray facts = Json.arr(o, "fact_sources");
        if (facts != null) {
            Map<String, SourceRef> unique = new LinkedHashMap<>();
            for (int i = 0; i < facts.length(); i++) {
                SourceRef s = SourceRef.fromJson(Json.obj(facts.getJSONObject(i), "source"));
                if (s != null && s.id != null) unique.put(s.id, s);
            }
            d.sources.addAll(unique.values());
        }
        return d;
    }
}
