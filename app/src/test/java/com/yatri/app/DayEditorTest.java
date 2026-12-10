package com.yatri.app;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.yatri.app.logic.ActivityDraft;
import com.yatri.app.logic.DayEditor;
import com.yatri.app.model.Activity;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class DayEditorTest {

    @Test
    public void draftsRoundTrip() {
        List<Activity> acts = Arrays.asList(
                new Activity("morning", "Hike", "Up the hill", 3.0, 500),
                new Activity("night", "Stargazing", null, null, null));
        List<ActivityDraft> drafts = DayEditor.toDrafts(acts);
        assertEquals("3", drafts.get(0).estDurationHours);
        assertEquals("500", drafts.get(0).estCostInr);
        assertEquals("", drafts.get(1).estCostInr);
        List<Activity> back = DayEditor.toActivities(drafts);
        assertEquals(3.0, back.get(0).estDurationHours, 0.0001);
        assertEquals(Integer.valueOf(500), back.get(0).estCostInr);
        assertNull(back.get(1).estCostInr);
        assertEquals("", back.get(1).description);
    }

    @Test
    public void validation() {
        assertNotNull(DayEditor.validate(new ActivityDraft("morning", "  ", "", "", "")));
        assertNotNull(DayEditor.validate(new ActivityDraft("morning", "A", "", "12.5", "")));
        assertNotNull(DayEditor.validate(new ActivityDraft("morning", "A", "", "", "25")));
        assertNotNull(DayEditor.validate(new ActivityDraft("morning", "A", "", "", "-1")));
        assertNull(DayEditor.validate(new ActivityDraft("morning", "A", "", "100", "1.5")));
    }

    @Test
    public void firstInvalidIndex() {
        List<ActivityDraft> d = new ArrayList<>();
        d.add(new ActivityDraft("morning", "Ok", "", "", ""));
        d.add(new ActivityDraft("evening", "", "", "", ""));
        assertEquals(1, DayEditor.firstInvalid(d));
    }

    @Test
    public void moveSwapsAndRespectsEdges() {
        List<ActivityDraft> d = new ArrayList<>();
        d.add(new ActivityDraft("morning", "A", "", "", ""));
        d.add(new ActivityDraft("evening", "B", "", "", ""));
        assertFalse(DayEditor.move(d, 0, -1));
        assertTrue(DayEditor.move(d, 0, 1));
        assertEquals("B", d.get(0).title);
        assertFalse(DayEditor.move(d, 1, 1));
    }
}
