package com.yatri.app.model;

import org.json.JSONException;
import org.json.JSONObject;

/** Curated permit decision from the backend. Status is one of: required, conditional,
 *  not_required, unknown, needs_confirmation. */
public class PermitDecision {
    public String status;
    public String explanation;
    public String travellerCategory;
    public String permitName;
    public String issuingAuthority;
    public String documents;
    public String steps;
    public String feeNote;
    public String officialUrl;
    public String sourceTitle;
    public String sourceUrl;
    public String verifiedAt;

    public static PermitDecision fromJson(JSONObject o) throws JSONException {
        if (o == null) throw new JSONException("Missing permit");
        PermitDecision p = new PermitDecision();
        p.status = Json.require(o, "status");
        p.explanation = Json.str(o, "explanation");
        p.travellerCategory = Json.str(o, "traveller_category");
        p.permitName = Json.str(o, "permit_name");
        p.issuingAuthority = Json.str(o, "issuing_authority");
        p.documents = Json.str(o, "documents");
        p.steps = Json.str(o, "steps");
        p.feeNote = Json.str(o, "fee_note");
        p.officialUrl = Json.str(o, "official_url");
        p.sourceTitle = Json.str(o, "source_title");
        p.sourceUrl = Json.str(o, "source_url");
        p.verifiedAt = Json.str(o, "verified_at");
        return p;
    }

    public boolean isRequired() {
        return "required".equals(status);
    }

    public boolean isNotRequired() {
        return "not_required".equals(status);
    }
}
