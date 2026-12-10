package com.yatri.app.logic;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Locale;

/** Display helpers. Missing facts always read as "unknown — verify locally". */
public final class Format {
    private Format() {}

    public static final String UNKNOWN = "Unknown — verify locally";
    private static final String[] MONTHS =
            {"Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};
    private static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH);
    private static final DateTimeFormatter DAY_TIME =
            DateTimeFormatter.ofPattern("d MMM yyyy, HH:mm", Locale.ENGLISH);

    public static String months(List<Integer> m) {
        if (m == null || m.isEmpty()) return UNKNOWN;
        StringBuilder sb = new StringBuilder();
        for (Integer x : m) {
            if (x == null || x < 1 || x > 12) continue;
            if (sb.length() > 0) sb.append(", ");
            sb.append(MONTHS[x - 1]);
        }
        return sb.length() == 0 ? UNKNOWN : sb.toString();
    }

    public static String date(String iso) {
        if (iso == null) return "";
        try {
            return LocalDate.parse(iso.length() > 10 ? iso.substring(0, 10) : iso).format(DAY);
        } catch (DateTimeParseException e) {
            return iso;
        }
    }

    public static String dateTime(String iso) {
        if (iso == null) return "";
        try {
            return OffsetDateTime.parse(iso).atZoneSameInstant(ZoneId.systemDefault()).format(DAY_TIME);
        } catch (DateTimeParseException e) {
            return iso;
        }
    }

    public static String inr(Integer n) {
        if (n == null) return "—";
        return (n < 0 ? "-₹" : "₹") + groupIndian(String.valueOf(Math.abs((long) n)));
    }

    /** Indian digit grouping (12,34,567); done by hand because java.text can't. */
    static String groupIndian(String digits) {
        if (digits.length() <= 3) return digits;
        String head = digits.substring(0, digits.length() - 3);
        StringBuilder sb = new StringBuilder();
        int first = head.length() % 2;
        if (first > 0) sb.append(head, 0, first);
        for (int i = first; i < head.length(); i += 2) {
            if (sb.length() > 0) sb.append(',');
            sb.append(head, i, i + 2);
        }
        return sb.append(',').append(digits.substring(digits.length() - 3)).toString();
    }

    public static String orUnknown(String v) {
        return v == null || v.trim().isEmpty() ? UNKNOWN : v;
    }

    public static String altitude(Integer m) {
        return m == null ? UNKNOWN : "~" + m + " m (approx.)";
    }

    public static String permitLabel(String status) {
        if (status == null) return "Permit: unknown — verify locally";
        switch (status) {
            case "required": return "Permit required";
            case "conditional": return "Permit may be required";
            case "not_required": return "No permit needed (verified)";
            case "needs_confirmation": return "Permit: needs confirmation";
            default: return "Permit: unknown — verify locally";
        }
    }

    public static String networkLabel(String q) {
        if (q == null) return UNKNOWN;
        switch (q) {
            case "good": return "Usually good (indicative)";
            case "limited": return "Limited / patchy (indicative)";
            case "none": return "Little or no signal (indicative)";
            default: return UNKNOWN;
        }
    }

    public static String humanize(String s) {
        if (s == null || s.isEmpty()) return "";
        String t = s.replace('_', ' ');
        return Character.toUpperCase(t.charAt(0)) + t.substring(1);
    }
}
