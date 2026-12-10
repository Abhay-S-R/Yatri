package com.yatri.app;

import static org.junit.Assert.assertEquals;

import com.yatri.app.logic.Format;

import org.junit.Test;

import java.util.Arrays;

public class FormatTest {

    @Test
    public void months() {
        assertEquals("Mar, Apr, Oct", Format.months(Arrays.asList(3, 4, 10)));
        assertEquals(Format.UNKNOWN, Format.months(null));
    }

    @Test
    public void dates() {
        assertEquals("10 Jan 2027", Format.date("2027-01-10"));
        assertEquals("bad", Format.date("bad"));
    }

    @Test
    public void inr() {
        assertEquals("₹1,25,000", Format.inr(125000));
        assertEquals("—", Format.inr(null));
        assertEquals("₹999", Format.inr(999));
        assertEquals("₹1,000", Format.inr(1000));
        assertEquals("₹12,34,567", Format.inr(1234567));
        assertEquals("₹1,00,00,000", Format.inr(10000000));
    }

    @Test
    public void permitNeverDefaultsToNotRequired() {
        assertEquals("Permit: unknown — verify locally", Format.permitLabel(null));
        assertEquals("Permit: unknown — verify locally", Format.permitLabel("whatever"));
        assertEquals("Permit: needs confirmation", Format.permitLabel("needs_confirmation"));
    }

    @Test
    public void unknownFallback() {
        assertEquals(Format.UNKNOWN, Format.orUnknown(" "));
        assertEquals("Religious sites", Format.humanize("religious_sites"));
    }
}
