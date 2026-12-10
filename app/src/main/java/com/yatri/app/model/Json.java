package com.yatri.app.model;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Null-safe org.json helpers. (Android's optString returns the text "null" for JSON null.) */
public final class Json {
    private Json() {}

    public static String str(JSONObject o, String key) {
        if (o == null || !o.has(key) || o.isNull(key)) return null;
        return o.optString(key, null);
    }

    public static Integer integer(JSONObject o, String key) {
        if (o == null || !o.has(key) || o.isNull(key)) return null;
        Object v = o.opt(key);
        return (v instanceof Number) ? ((Number) v).intValue() : null;
    }

    public static Double dbl(JSONObject o, String key) {
        if (o == null || !o.has(key) || o.isNull(key)) return null;
        Object v = o.opt(key);
        return (v instanceof Number) ? ((Number) v).doubleValue() : null;
    }

    public static boolean bool(JSONObject o, String key) {
        return o != null && o.optBoolean(key, false);
    }

    public static JSONObject obj(JSONObject o, String key) {
        if (o == null || !o.has(key) || o.isNull(key)) return null;
        return o.optJSONObject(key);
    }

    public static JSONArray arr(JSONObject o, String key) {
        if (o == null || !o.has(key) || o.isNull(key)) return null;
        return o.optJSONArray(key);
    }

    public static List<Integer> intList(JSONObject o, String key) {
        JSONArray a = arr(o, key);
        if (a == null) return null;
        List<Integer> out = new ArrayList<>();
        for (int i = 0; i < a.length(); i++) out.add(a.optInt(i));
        return out;
    }

    public static List<String> strList(JSONObject o, String key) {
        JSONArray a = arr(o, key);
        if (a == null) return Collections.emptyList();
        List<String> out = new ArrayList<>();
        for (int i = 0; i < a.length(); i++) out.add(a.optString(i));
        return out;
    }

    public static String require(JSONObject o, String key) throws JSONException {
        String v = str(o, key);
        if (v == null) throw new JSONException("Missing field: " + key);
        return v;
    }

    /** Puts a value, mapping Java null to JSON null. */
    public static void put(JSONObject o, String key, Object value) throws JSONException {
        o.put(key, value == null ? JSONObject.NULL : value);
    }
}
