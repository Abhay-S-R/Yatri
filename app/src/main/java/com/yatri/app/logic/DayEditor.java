package com.yatri.app.logic;

import com.yatri.app.model.Activity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Pure day-editing logic used by DayEditActivity (and unit-tested on the JVM). */
public final class DayEditor {
    private DayEditor() {}

    public static final int MAX_ACTIVITIES = 10;

    public static List<ActivityDraft> toDrafts(List<Activity> activities) {
        List<ActivityDraft> out = new ArrayList<>();
        for (Activity a : activities) {
            out.add(new ActivityDraft(
                    a.timeOfDay,
                    a.title,
                    a.description == null ? "" : a.description,
                    a.estCostInr == null ? "" : String.valueOf(a.estCostInr),
                    a.estDurationHours == null ? "" : stripZero(a.estDurationHours)));
        }
        return out;
    }

    private static String stripZero(double d) {
        return d == Math.rint(d) ? String.valueOf((long) d) : String.valueOf(d);
    }

    /** Returns the error for one draft, or null if it is valid. */
    public static String validate(ActivityDraft d) {
        String title = d.title == null ? "" : d.title.trim();
        if (title.isEmpty()) return "Title is required.";
        if (title.length() > 120) return "Title is too long (max 120).";
        if (d.description != null && d.description.length() > 600) {
            return "Notes are too long (max 600).";
        }
        String cost = d.estCostInr == null ? "" : d.estCostInr.trim();
        if (!cost.isEmpty() && !cost.matches("\\d{1,7}")) return "Cost must be a whole number of rupees.";
        String hrs = d.estDurationHours == null ? "" : d.estDurationHours.trim();
        if (!hrs.isEmpty() && (!hrs.matches("\\d+(\\.\\d+)?") || Double.parseDouble(hrs) > 24)) {
            return "Duration must be between 0 and 24 hours.";
        }
        return null;
    }

    /** Index of the first invalid draft, or -1. */
    public static int firstInvalid(List<ActivityDraft> drafts) {
        for (int i = 0; i < drafts.size(); i++) if (validate(drafts.get(i)) != null) return i;
        return -1;
    }

    public static List<Activity> toActivities(List<ActivityDraft> drafts) {
        List<Activity> out = new ArrayList<>();
        for (ActivityDraft d : drafts) {
            String cost = d.estCostInr == null ? "" : d.estCostInr.trim();
            String hrs = d.estDurationHours == null ? "" : d.estDurationHours.trim();
            out.add(new Activity(
                    d.timeOfDay,
                    d.title.trim(),
                    d.description == null ? "" : d.description.trim(),
                    hrs.isEmpty() ? null : Double.valueOf(hrs),
                    cost.isEmpty() ? null : Integer.valueOf(cost)));
        }
        return out;
    }

    /** Swaps item i with its neighbour; no-op at the edges. */
    public static boolean move(List<ActivityDraft> drafts, int i, int dir) {
        int j = i + dir;
        if (i < 0 || i >= drafts.size() || j < 0 || j >= drafts.size()) return false;
        Collections.swap(drafts, i, j);
        return true;
    }
}
