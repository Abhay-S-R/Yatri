package com.yatri.app.model;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class TripDay {
    public int dayNo;
    public String date;
    public String base;
    public String travelNote;
    public List<Activity> activities = new ArrayList<>();

    public static TripDay fromJson(JSONObject o) throws JSONException {
        TripDay d = new TripDay();
        if (!o.has("day_no")) throw new JSONException("Missing day_no");
        d.dayNo = o.getInt("day_no");
        d.date = Json.require(o, "date");
        d.base = Json.str(o, "base");
        d.travelNote = Json.str(o, "travel_note");
        JSONArray acts = Json.arr(o, "activities");
        if (acts == null) throw new JSONException("Missing activities");
        for (int i = 0; i < acts.length(); i++) d.activities.add(Activity.fromJson(acts.getJSONObject(i)));
        return d;
    }
}
