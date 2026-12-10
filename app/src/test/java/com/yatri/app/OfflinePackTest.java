package com.yatri.app;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

import com.yatri.app.model.OfflinePack;
import com.yatri.app.offline.OfflinePackValidator;
import com.yatri.app.offline.PackSplitter;

import org.json.JSONObject;
import org.junit.Test;

public class OfflinePackTest {

    @Test
    public void validPackParses() throws Exception {
        OfflinePack p = OfflinePackValidator.validate(Fixtures.PACK);
        assertEquals("112", p.emergencyNumber);
        assertEquals("t1", p.trip.id);
        assertEquals(1500, (int) p.altitudeM);
    }

    @Test
    public void rejectsWrongVersion() {
        expectInvalid(Fixtures.PACK.replace("\"pack_version\":1", "\"pack_version\":2"));
    }

    @Test
    public void rejectsMissingTrip() throws Exception {
        JSONObject o = new JSONObject(Fixtures.PACK);
        o.remove("trip");
        expectInvalid(o.toString());
    }

    @Test
    public void rejectsTruncatedJson() {
        expectInvalid(Fixtures.PACK.substring(0, Fixtures.PACK.length() / 2));
    }

    @Test
    public void rejectsMissingEmergencyNumber() throws Exception {
        JSONObject o = new JSONObject(Fixtures.PACK);
        o.getJSONObject("destination").remove("emergency_number");
        expectInvalid(o.toString());
    }

    @Test
    public void splitAndJoinRoundTrip() throws Exception {
        PackSplitter.Parts parts = PackSplitter.split(Fixtures.PACK);
        assertEquals(2, parts.dayJson.size());
        assertEquals(3, parts.itemIds.size());
        assertEquals("c1", parts.itemIds.get(0));
        String joined = PackSplitter.join(parts.baseJson, parts.dayJson, parts.itemJson);
        OfflinePack p = OfflinePackValidator.validate(joined);
        assertEquals(2, p.trip.days.size());
        assertEquals(3, p.trip.checklist.size());
        assertEquals("Binoculars", p.trip.checklist.get(2).label);
    }

    @Test
    public void joinWithMissingDaysIsInvalid() throws Exception {
        PackSplitter.Parts parts = PackSplitter.split(Fixtures.PACK);
        String joined = PackSplitter.join(parts.baseJson, new java.util.ArrayList<>(), parts.itemJson);
        expectInvalid(joined);
    }

    private static void expectInvalid(String json) {
        try {
            OfflinePackValidator.validate(json);
            fail("expected InvalidPackException");
        } catch (OfflinePackValidator.InvalidPackException expected) {
            // ok
        }
    }
}
