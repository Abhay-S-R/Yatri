package com.yatri.app.model;

import org.json.JSONObject;

public class CultureCard {
    public String id;
    public String kind;
    public String title;
    public String body;
    public String reviewStatus;
    public SourceRef source;

    public static CultureCard fromJson(JSONObject o) {
        CultureCard c = new CultureCard();
        c.id = Json.str(o, "id");
        c.kind = Json.str(o, "kind");
        c.title = Json.str(o, "title");
        c.body = Json.str(o, "body");
        c.reviewStatus = Json.str(o, "review_status");
        c.source = SourceRef.fromJson(Json.obj(o, "source"));
        return c;
    }
}
