package com.yatri.app.model;

import org.json.JSONObject;

public class SourceRef {
    public String id;
    public String publisher;
    public String title;
    public String url;
    public String retrievedAt;

    public static SourceRef fromJson(JSONObject o) {
        if (o == null) return null;
        SourceRef s = new SourceRef();
        s.id = Json.str(o, "id");
        s.publisher = Json.str(o, "publisher");
        s.title = Json.str(o, "title");
        s.url = Json.str(o, "url");
        s.retrievedAt = Json.str(o, "retrieved_at");
        return s;
    }
}
