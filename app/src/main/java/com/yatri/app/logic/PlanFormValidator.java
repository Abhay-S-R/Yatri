package com.yatri.app.logic;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.LinkedHashMap;
import java.util.Map;

/** Client-side checks before calling POST /trips/generate. The backend re-validates. */
public final class PlanFormValidator {
    private PlanFormValidator() {}

    public static final String DESTINATION = "destination";
    public static final String START = "start";
    public static final String END = "end";
    public static final String BUDGET = "budget";

    public static LocalDate parseDate(String iso) {
        if (iso == null || !iso.matches("\\d{4}-\\d{2}-\\d{2}")) return null;
        try {
            return LocalDate.parse(iso);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    /** Inclusive day count, or null if either date is invalid. */
    public static Integer tripLength(String start, String end) {
        LocalDate s = parseDate(start);
        LocalDate e = parseDate(end);
        if (s == null || e == null) return null;
        return (int) ChronoUnit.DAYS.between(s, e) + 1;
    }

    /** Parses "₹25,000" / "25000" style input; null if not a whole number. */
    public static Integer parseBudget(String raw) {
        if (raw == null) return null;
        String cleaned = raw.replaceAll("[,\\s₹]", "");
        if (!cleaned.matches("\\d{1,9}")) return null;
        return Integer.parseInt(cleaned);
    }

    /** Field -> error message. Empty map means valid. */
    public static Map<String, String> validate(String destinationId, String start, String end,
                                               String budget, LocalDate today, int maxDays) {
        Map<String, String> errors = new LinkedHashMap<>();
        if (destinationId == null || destinationId.isEmpty()) {
            errors.put(DESTINATION, "Choose a destination.");
        }
        LocalDate s = parseDate(start);
        LocalDate e = parseDate(end);
        if (s == null) errors.put(START, "Pick a valid start date.");
        else if (s.isBefore(today)) errors.put(START, "Start date cannot be in the past.");
        if (e == null) errors.put(END, "Pick a valid end date.");
        if (s != null && e != null) {
            long len = ChronoUnit.DAYS.between(s, e) + 1;
            if (len < 1) errors.put(END, "End date must be on or after the start date.");
            else if (len > maxDays) errors.put(END, "Trips can be at most " + maxDays + " days.");
        }
        Integer b = parseBudget(budget);
        if (b == null) errors.put(BUDGET, "Enter a whole number.");
        else if (b < 1000) errors.put(BUDGET, "Budget must be at least ₹1,000.");
        else if (b > 10_000_000) errors.put(BUDGET, "Budget is too large.");
        return errors;
    }
}
