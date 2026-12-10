package com.yatri.app.model;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class TripSummary {
    public String id;
    public String destinationId;
    public String destinationName;
    public String destinationState;
    public String startDate;
    public String endDate;
    public String summary;

    protected void readSummary(JSONObject o) throws JSONException {
        id = Json.require(o, "id");
        JSONObject dest = Json.obj(o, "destination");
        if (dest == null) throw new JSONException("Missing destination");
        destinationId = Json.str(dest, "id");
        destinationName = Json.require(dest, "name");
        destinationState = Json.str(dest, "state");
        startDate = Json.require(o, "start_date");
        endDate = Json.require(o, "end_date");
        summary = Json.str(o, "summary");
    }

    public static TripSummary fromJson(JSONObject o) throws JSONException {
        TripSummary t = new TripSummary();
        t.readSummary(o);
        return t;
    }

    public static List<TripSummary> listFromJson(JSONArray a) throws JSONException {
        List<TripSummary> out = new ArrayList<>();
        for (int i = 0; i < a.length(); i++) out.add(fromJson(a.getJSONObject(i)));
        return out;
    }
}
