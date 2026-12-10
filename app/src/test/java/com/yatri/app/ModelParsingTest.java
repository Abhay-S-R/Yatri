package com.yatri.app;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.yatri.app.model.Activity;
import com.yatri.app.model.Trip;
import com.yatri.app.model.TripRequest;

import org.json.JSONObject;
import org.junit.Test;

import java.util.Arrays;

public class ModelParsingTest {

    @Test
    public void parsesTrip() throws Exception {
        Trip t = Trip.fromJson(new JSONObject(Fixtures.TRIP));
        assertEquals("t1", t.id);
        assertEquals("Ziro", t.destinationName);
        assertEquals(20000, t.budgetInr);
        assertNull(t.estimatedBudgetInr);
        assertEquals(2, t.days.size());
        assertEquals("Hapoli", t.days.get(0).base);
        assertNull("JSON null must not become the text \"null\"", t.days.get(0).travelNote);
        assertNull(t.days.get(1).base);
        assertEquals(2.5, t.days.get(0).activities.get(0).estDurationHours, 0.0001);
        assertNull(t.days.get(0).activities.get(0).estCostInr);
        assertTrue(t.permit.isRequired());
        assertNull(t.permit.feeNote);
        assertEquals(2, t.itemsOfKind("packing").size());
        assertEquals(1, t.itemsOfKind("permit", "document").size());
        assertTrue(t.checklist.get(2).isUserItem());
        assertEquals(Arrays.asList("nature", "culture"), t.interests);
    }

    @Test
    public void activityRoundTripsNulls() throws Exception {
        Activity a = new Activity("evening", "Dinner", "", null, 300);
        JSONObject o = a.toJson();
        assertTrue(o.isNull("est_duration_hours"));
        assertEquals(300, o.getInt("est_cost_inr"));
        Activity back = Activity.fromJson(o);
        assertNull(back.estDurationHours);
        assertEquals("Dinner", back.title);
    }

    @Test
    public void tripRequestJson() throws Exception {
        TripRequest r = new TripRequest();
        r.destinationId = "ziro";
        r.startDate = "2027-01-10";
        r.endDate = "2027-01-12";
        r.budgetInr = 15000;
        r.groupType = "solo";
        r.pace = "moderate";
        r.interests.add("food");
        JSONObject o = r.toJson();
        assertEquals("ziro", o.getString("destination_id"));
        assertEquals(15000, o.getInt("budget_inr"));
        assertEquals("food", o.getJSONArray("interests").getString(0));
        assertFalse(o.has("traveller_category"));
    }
}
