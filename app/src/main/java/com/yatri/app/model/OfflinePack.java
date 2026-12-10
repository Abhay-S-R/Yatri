package com.yatri.app.model;

import org.json.JSONException;
import org.json.JSONObject;

/** Read-only trip snapshot returned by GET /trips/{id}/offline-pack. */
public class OfflinePack {
    public static final int SUPPORTED_VERSION = 1;

    public int packVersion;
    public String generatedAt;
    public Trip trip;
    public String destName;
    public String destState;
    public Integer altitudeM;
    public String howToReach;
    public String roadAccessNote;
    public String networkNote;
    public String nearestHospitalNote;
    public String nearestAtmNote;
    public String emergencyNumber;
    public String seedVersion;

    public static OfflinePack fromJson(JSONObject o) throws JSONException {
        OfflinePack p = new OfflinePack();
        p.packVersion = o.optInt("pack_version", -1);
        if (p.packVersion != SUPPORTED_VERSION) {
            throw new JSONException("Unsupported pack version: " + p.packVersion);
        }
        p.generatedAt = Json.require(o, "generated_at");
        p.trip = Trip.fromJson(Json.obj(o, "trip"));
        JSONObject d = Json.obj(o, "destination");
        if (d == null) throw new JSONException("Missing destination");
        p.destName = Json.require(d, "name");
        p.destState = Json.str(d, "state");
        p.altitudeM = Json.integer(d, "altitude_m");
        p.howToReach = Json.str(d, "how_to_reach");
        p.roadAccessNote = Json.str(d, "road_access_note");
        p.networkNote = Json.str(d, "network_note");
        p.nearestHospitalNote = Json.str(d, "nearest_hospital_note");
        p.nearestAtmNote = Json.str(d, "nearest_atm_note");
        p.emergencyNumber = Json.require(d, "emergency_number");
        p.seedVersion = Json.str(d, "seed_version");
        return p;
    }
}
