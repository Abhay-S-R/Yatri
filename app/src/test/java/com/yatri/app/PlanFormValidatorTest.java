package com.yatri.app;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.yatri.app.logic.PlanFormValidator;

import org.junit.Test;

import java.time.LocalDate;
import java.util.Map;

public class PlanFormValidatorTest {
    private static final LocalDate TODAY = LocalDate.of(2026, 12, 10);

    private Map<String, String> v(String dest, String s, String e, String b) {
        return PlanFormValidator.validate(dest, s, e, b, TODAY, 7);
    }

    @Test
    public void validForm() {
        assertTrue(v("ziro", "2026-12-20", "2026-12-23", "25,000").isEmpty());
    }

    @Test
    public void missingDestination() {
        assertTrue(v(null, "2026-12-20", "2026-12-21", "5000").containsKey(PlanFormValidator.DESTINATION));
    }

    @Test
    public void pastStart() {
        assertTrue(v("ziro", "2026-12-01", "2026-12-02", "5000").containsKey(PlanFormValidator.START));
    }

    @Test
    public void endBeforeStart() {
        assertTrue(v("ziro", "2026-12-20", "2026-12-19", "5000").containsKey(PlanFormValidator.END));
    }

    @Test
    public void tooLong() {
        assertTrue(v("ziro", "2026-12-20", "2026-12-27", "5000").containsKey(PlanFormValidator.END));
        assertTrue(v("ziro", "2026-12-20", "2026-12-26", "5000").isEmpty());
    }

    @Test
    public void budgetBounds() {
        assertTrue(v("ziro", "2026-12-20", "2026-12-20", "999").containsKey(PlanFormValidator.BUDGET));
        assertTrue(v("ziro", "2026-12-20", "2026-12-20", "abc").containsKey(PlanFormValidator.BUDGET));
        assertTrue(v("ziro", "2026-12-20", "2026-12-20", "10000001").containsKey(PlanFormValidator.BUDGET));
        assertTrue(v("ziro", "2026-12-20", "2026-12-20", "₹ 1,000").isEmpty());
    }

    @Test
    public void helpers() {
        assertNull(PlanFormValidator.parseDate("2026-02-30"));
        assertNull(PlanFormValidator.parseDate("20-12-2026"));
        assertEquals(Integer.valueOf(4), PlanFormValidator.tripLength("2026-12-20", "2026-12-23"));
        assertEquals(Integer.valueOf(25000), PlanFormValidator.parseBudget("25,000"));
    }
}
