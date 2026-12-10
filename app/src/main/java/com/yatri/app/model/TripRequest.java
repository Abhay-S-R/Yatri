package com.yatri.app.model;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class TripRequest {
    public String destinationId;
    public String startDate;
    public String endDate;
    public int budgetInr;
    public String groupType;
    public String pace;
    public List<String> interests = new ArrayList<>();

    public JSONObject toJson() throws JSONException {
        JSONObject o = new JSONObject();
        o.put("destination_id", destinationId);
        o.put("start_date", startDate);
        o.put("end_date", endDate);
        o.put("budget_inr", budgetInr);
        o.put("group_type", groupType);
        o.put("pace", pace);
        JSONArray a = new JSONArray();
        for (String i : interests) a.put(i);
        o.put("interests", a);
        return o;
    }
}
