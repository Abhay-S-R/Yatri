package com.yatri.app.model;

import org.json.JSONException;
import org.json.JSONObject;

public class ChecklistItem {
    public String id;
    /** packing | permit | document */
    public String kind;
    public String category;
    public String label;
    public String reason;
    public boolean checked;
    /** rule | curated | user */
    public String sourceKind;

    public static ChecklistItem fromJson(JSONObject o) throws JSONException {
        ChecklistItem c = new ChecklistItem();
        c.id = Json.require(o, "id");
        c.kind = Json.require(o, "kind");
        c.category = Json.str(o, "category");
        c.label = Json.require(o, "label");
        c.reason = Json.str(o, "reason");
        c.checked = Json.bool(o, "checked");
        c.sourceKind = Json.str(o, "source_kind");
        return c;
    }

    public boolean isUserItem() {
        return "user".equals(sourceKind);
    }
}
