package com.yatri.app.model;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class DestinationSummary {
    public String id;
    public String name;
    public String state;
    public String district;
    public Integer altitudeM;
    public List<Integer> bestMonths;
    public String overview;
    public String networkQuality;
    public String permitStatus;
    public String reviewStatus;

    protected void readSummary(JSONObject o) throws JSONException {
        id = Json.require(o, "id");
        name = Json.require(o, "name");
        state = Json.str(o, "state");
        district = Json.str(o, "district");
        altitudeM = Json.integer(o, "altitude_m");
        bestMonths = Json.intList(o, "best_months");
        overview = Json.str(o, "overview");
        networkQuality = Json.str(o, "network_quality");
        permitStatus = Json.str(o, "permit_status");
        reviewStatus = Json.str(o, "review_status");
    }

    public static DestinationSummary fromJson(JSONObject o) throws JSONException {
        DestinationSummary d = new DestinationSummary();
        d.readSummary(o);
        return d;
    }

    public static List<DestinationSummary> listFromJson(JSONArray a) throws JSONException {
        List<DestinationSummary> out = new ArrayList<>();
        for (int i = 0; i < a.length(); i++) out.add(fromJson(a.getJSONObject(i)));
        return out;
    }
}
