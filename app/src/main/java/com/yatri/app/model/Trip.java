package com.yatri.app.model;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class Trip extends TripSummary {
    public int budgetInr;
    public String groupType;
    public String pace;
    public List<String> interests = new ArrayList<>();
    public Integer estimatedBudgetInr;
    public String estimateLabel;
    public List<String> warnings = new ArrayList<>();
    public PermitDecision permit;
    public List<TripDay> days = new ArrayList<>();
    public List<ChecklistItem> checklist = new ArrayList<>();

    public static Trip fromJson(JSONObject o) throws JSONException {
        Trip t = new Trip();
        t.readSummary(o);
        t.budgetInr = o.optInt("budget_inr", 0);
        t.groupType = Json.str(o, "group_type");
        t.pace = Json.str(o, "pace");
        t.interests = Json.strList(o, "interests");
        t.estimatedBudgetInr = Json.integer(o, "estimated_budget_inr");
        String label = Json.str(o, "estimate_label");
        t.estimateLabel = label == null ? "AI estimate — not verified" : label;
        t.warnings = Json.strList(o, "warnings");
        t.permit = PermitDecision.fromJson(Json.obj(o, "permit"));
        JSONArray days = Json.arr(o, "days");
        if (days == null) throw new JSONException("Missing days");
        for (int i = 0; i < days.length(); i++) t.days.add(TripDay.fromJson(days.getJSONObject(i)));
        JSONArray items = Json.arr(o, "checklist");
        if (items == null) throw new JSONException("Missing checklist");
        for (int i = 0; i < items.length(); i++) {
            t.checklist.add(ChecklistItem.fromJson(items.getJSONObject(i)));
        }
        return t;
    }

    public List<ChecklistItem> itemsOfKind(String... kinds) {
        List<ChecklistItem> out = new ArrayList<>();
        for (ChecklistItem i : checklist) {
            for (String k : kinds) {
                if (k.equals(i.kind)) {
                    out.add(i);
                    break;
                }
            }
        }
        return out;
    }

    public TripDay day(int dayNo) {
        for (TripDay d : days) if (d.dayNo == dayNo) return d;
        return null;
    }
}
