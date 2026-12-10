package com.yatri.app.offline;

import com.yatri.app.model.OfflinePack;

import org.json.JSONException;
import org.json.JSONObject;

/** Rejects anything that isn't a complete pack, so a broken payload is never shown as a
 *  downloaded trip. Pure Java (org.json only). */
public final class OfflinePackValidator {
    private OfflinePackValidator() {}

    public static class InvalidPackException extends Exception {
        public InvalidPackException(String message) {
            super(message);
        }
    }

    public static OfflinePack validate(String json) throws InvalidPackException {
        if (json == null) throw new InvalidPackException("Empty pack");
        try {
            OfflinePack pack = OfflinePack.fromJson(new JSONObject(json));
            if (pack.trip.days.isEmpty()) throw new InvalidPackException("Trip has no days");
            return pack;
        } catch (JSONException e) {
            throw new InvalidPackException("Invalid pack: " + e.getMessage());
        }
    }
}
