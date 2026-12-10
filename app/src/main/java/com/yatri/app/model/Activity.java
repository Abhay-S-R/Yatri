package com.yatri.app.model;

import org.json.JSONException;
import org.json.JSONObject;

public class Activity {
    public static final String[] TIMES_OF_DAY = {"morning", "afternoon", "evening", "night"};

    public String timeOfDay;
    public String title;
    public String description;
    public Double estDurationHours;
    public Integer estCostInr;

    public Activity() {}

    public Activity(String timeOfDay, String title, String description,
                    Double estDurationHours, Integer estCostInr) {
        this.timeOfDay = timeOfDay;
        this.title = title;
        this.description = description;
        this.estDurationHours = estDurationHours;
        this.estCostInr = estCostInr;
    }

    public static Activity fromJson(JSONObject o) throws JSONException {
        Activity a = new Activity();
        a.timeOfDay = Json.require(o, "time_of_day");
        a.title = Json.require(o, "title");
        String d = Json.str(o, "description");
        a.description = d == null ? "" : d;
        a.estDurationHours = Json.dbl(o, "est_duration_hours");
        a.estCostInr = Json.integer(o, "est_cost_inr");
        return a;
    }

    public JSONObject toJson() throws JSONException {
        JSONObject o = new JSONObject();
        o.put("time_of_day", timeOfDay);
        o.put("title", title);
        o.put("description", description == null ? "" : description);
        Json.put(o, "est_duration_hours", estDurationHours);
        Json.put(o, "est_cost_inr", estCostInr);
        return o;
    }
}
