package com.yatri.app.logic;

/** Editable activity; numbers stay as text while the user types. */
public class ActivityDraft {
    public String timeOfDay = "morning";
    public String title = "";
    public String description = "";
    public String estCostInr = "";
    public String estDurationHours = "";

    public ActivityDraft() {}

    public ActivityDraft(String timeOfDay, String title, String description,
                         String estCostInr, String estDurationHours) {
        this.timeOfDay = timeOfDay;
        this.title = title;
        this.description = description;
        this.estCostInr = estCostInr;
        this.estDurationHours = estDurationHours;
    }
}
