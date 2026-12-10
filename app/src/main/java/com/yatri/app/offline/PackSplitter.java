package com.yatri.app.offline;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/**
 * Splits an offline pack into rows (trip metadata, one row per day, one per checklist item)
 * and joins them back. Pure Java so it is unit-tested on the JVM.
 */
public final class PackSplitter {
    private PackSplitter() {}

    public static class Parts {
        public String baseJson;
        public final List<Integer> dayNos = new ArrayList<>();
        public final List<String> dayJson = new ArrayList<>();
        public final List<String> itemIds = new ArrayList<>();
        public final List<String> itemJson = new ArrayList<>();
    }

    public static Parts split(String packJson) throws JSONException {
        JSONObject pack = new JSONObject(packJson);
        JSONObject trip = pack.getJSONObject("trip");
        JSONArray days = trip.getJSONArray("days");
        JSONArray items = trip.getJSONArray("checklist");
        Parts p = new Parts();
        for (int i = 0; i < days.length(); i++) {
            JSONObject d = days.getJSONObject(i);
            p.dayNos.add(d.getInt("day_no"));
            p.dayJson.add(d.toString());
        }
        for (int i = 0; i < items.length(); i++) {
            JSONObject it = items.getJSONObject(i);
            p.itemIds.add(it.getString("id"));
            p.itemJson.add(it.toString());
        }
        trip.remove("days");
        trip.remove("checklist");
        p.baseJson = pack.toString();
        return p;
    }

    public static String join(String baseJson, List<String> dayJson, List<String> itemJson)
            throws JSONException {
        JSONObject pack = new JSONObject(baseJson);
        JSONObject trip = pack.getJSONObject("trip");
        JSONArray days = new JSONArray();
        for (String d : dayJson) days.put(new JSONObject(d));
        JSONArray items = new JSONArray();
        for (String i : itemJson) items.put(new JSONObject(i));
        trip.put("days", days);
        trip.put("checklist", items);
        return pack.toString();
    }
}
