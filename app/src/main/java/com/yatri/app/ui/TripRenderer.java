package com.yatri.app.ui;

import android.content.Context;
import android.text.InputType;
import android.view.View;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.ProgressBar;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputLayout;
import com.yatri.app.R;
import com.yatri.app.logic.Format;
import com.yatri.app.model.Activity;
import com.yatri.app.model.ChecklistItem;
import com.yatri.app.model.Trip;
import com.yatri.app.model.TripDay;

import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Renders a trip as Itinerary / Packing / Permits tabs. Used by TripActivity (editable)
 * and OfflineTripActivity (read-only).
 */
public class TripRenderer {

    public interface Listener {
        void onToggle(ChecklistItem item, boolean checked, CheckBox box);

        void onAddItem(String label, TextInputLayout field, MaterialButton button);

        void onDeleteItem(ChecklistItem item);

        void onEditDay(int dayNo);
    }

    private static final String[] TABS = {"itinerary", "packing", "permits"};

    private final Context c;
    private final LinearLayout root;
    private final boolean readOnly;
    private final Listener listener;
    private Trip trip;
    private View header;
    private String tab = "itinerary";

    public TripRenderer(Context c, LinearLayout root, boolean readOnly, Listener listener) {
        this.c = c;
        this.root = root;
        this.readOnly = readOnly;
        this.listener = listener;
    }

    public void setHeader(View header) {
        this.header = header;
    }

    public void render(Trip t) {
        this.trip = t;
        root.removeAllViews();
        Ui.add(root, Ui.text(c, trip.destinationName, Ui.Text.TITLE), 2);
        Ui.add(root, Ui.text(c, trip.destinationState + " · " + Format.date(trip.startDate) + " – "
                + Format.date(trip.endDate), Ui.Text.SMALL));
        if (header != null) {
            if (header.getParent() != null) ((LinearLayout) header.getParent()).removeView(header);
            Ui.add(root, header);
        }
        if (!trip.permit.isNotRequired()) {
            boolean req = trip.permit.isRequired();
            Ui.add(root, Ui.banner(c, req ? Ui.Tone.DANGER : Ui.Tone.WARNING,
                    req ? "Permit required: " + (trip.permit.permitName == null ? "see Permits"
                            : trip.permit.permitName)
                            : "Check permit requirements before you go",
                    "See the Permits tab for the official link and documents."));
        }
        Set<String> sel = new HashSet<>(Collections.singleton(tab));
        Ui.add(root, Ui.choices(c, TABS, null, sel, true, s -> {
            if (!s.isEmpty()) {
                tab = s.iterator().next();
                render(trip);
            }
        }));
        switch (tab) {
            case "packing":
                renderPacking();
                break;
            case "permits":
                renderPermits();
                break;
            default:
                renderItinerary();
        }
    }

    private void renderItinerary() {
        LinearLayout summary = Ui.card(c);
        Ui.add(summary, Ui.text(c, trip.summary, Ui.Text.BODY), 6);
        Ui.add(summary, Ui.text(c, "Your budget: " + Format.inr(trip.budgetInr)
                + " · Estimated cost: " + Format.inr(trip.estimatedBudgetInr), Ui.Text.SMALL), 2);
        android.widget.TextView est = Ui.text(c, trip.estimateLabel + ". Costs and times are rough.",
                Ui.Text.SMALL);
        est.setTextColor(Ui.color(c, R.color.warning));
        Ui.add(summary, est, 0);
        Ui.add(root, summary);
        if (!trip.warnings.isEmpty()) {
            Ui.add(root, Ui.banner(c, Ui.Tone.WARNING, "Things to keep in mind",
                    String.join("\n", trip.warnings)));
        }
        for (TripDay d : trip.days) Ui.add(root, dayCard(d));
    }

    private View dayCard(TripDay d) {
        LinearLayout card = Ui.card(c);
        Ui.add(card, Ui.text(c, "Day " + d.dayNo + " · " + Format.date(d.date), Ui.Text.HEADING), 2);
        if (d.base != null) Ui.add(card, Ui.text(c, "Base: " + d.base, Ui.Text.SMALL), 6);
        if (d.activities.isEmpty()) Ui.add(card, Ui.text(c, "No activities planned.", Ui.Text.SMALL), 4);
        for (Activity a : d.activities) {
            Ui.add(card, Ui.text(c, Format.humanize(a.timeOfDay) + " — " + a.title, Ui.Text.BODY), 0);
            if (a.description != null && !a.description.isEmpty()) {
                Ui.add(card, Ui.text(c, a.description, Ui.Text.SMALL), 0);
            }
            if (a.estCostInr != null || a.estDurationHours != null) {
                StringBuilder sb = new StringBuilder("AI estimate:");
                if (a.estDurationHours != null) sb.append(" ~").append(a.estDurationHours).append(" h");
                if (a.estCostInr != null) sb.append(" · ~").append(Format.inr(a.estCostInr));
                android.widget.TextView e = Ui.text(c, sb.toString(), Ui.Text.SMALL);
                e.setTextColor(Ui.color(c, R.color.warning));
                Ui.add(card, e, 0);
            }
            Ui.add(card, new View(c), 6);
        }
        if (d.travelNote != null) Ui.add(card, Ui.text(c, "Travel: " + d.travelNote, Ui.Text.SMALL), 4);
        if (!readOnly && listener != null) {
            Ui.add(card, Ui.button(c, "Edit day " + d.dayNo, Ui.Variant.SECONDARY,
                    v -> listener.onEditDay(d.dayNo)), 0);
        }
        return card;
    }

    private void renderPacking() {
        Ui.add(root, checklistCard("Packing list", trip.itemsOfKind("packing")));
        if (!readOnly && listener != null) {
            LinearLayout add = Ui.card(c);
            TextInputLayout field = Ui.field(c, "Add your own item (e.g. Binoculars)", "",
                    InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
            Ui.add(add, field, 8);
            MaterialButton btn = Ui.button(c, "Add item", Ui.Variant.SECONDARY, null);
            btn.setOnClickListener(v -> {
                String label = Ui.value(field).trim();
                if (label.isEmpty()) {
                    field.setError("Enter an item.");
                    return;
                }
                if (label.length() > 120) {
                    field.setError("Max 120 characters.");
                    return;
                }
                field.setError(null);
                listener.onAddItem(label, field, btn);
            });
            Ui.add(add, btn, 0);
            Ui.add(root, add);
        }
        Ui.add(root, Ui.text(c, "Packing items come from fixed rules (altitude, season, "
                + "connectivity, activities) — not from AI.", Ui.Text.SMALL));
    }

    private void renderPermits() {
        Ui.add(root, Ui.permitCard(c, trip.permit, readOnly));
        Ui.add(root, checklistCard("Permit & document checklist", trip.itemsOfKind("permit", "document")));
    }

    private View checklistCard(String title, List<ChecklistItem> items) {
        LinearLayout card = Ui.card(c);
        Ui.add(card, Ui.text(c, title, Ui.Text.HEADING), 4);
        int done = Ui.countChecked(items);
        Ui.add(card, Ui.text(c, done + " of " + items.size() + " done", Ui.Text.SMALL), 4);
        ProgressBar bar = new ProgressBar(c, null, android.R.attr.progressBarStyleHorizontal);
        bar.setMax(Math.max(items.size(), 1));
        bar.setProgress(done);
        bar.setProgressTintList(android.content.res.ColorStateList.valueOf(Ui.color(c, R.color.primary)));
        Ui.add(card, bar, 8);
        Map<String, java.util.ArrayList<ChecklistItem>> groups = new LinkedHashMap<>();
        for (ChecklistItem i : items) {
            String key = i.category == null ? "other" : i.category;
            if (!groups.containsKey(key)) groups.put(key, new java.util.ArrayList<>());
            groups.get(key).add(i);
        }
        for (Map.Entry<String, java.util.ArrayList<ChecklistItem>> g : groups.entrySet()) {
            Ui.add(card, Ui.text(c, Format.humanize(g.getKey()), Ui.Text.LABEL), 2);
            for (ChecklistItem i : g.getValue()) {
                Ui.add(card, Ui.checklistRow(c, i, readOnly,
                        listener == null ? null : listener::onToggle,
                        listener == null ? null : listener::onDeleteItem), 2);
            }
        }
        if (items.isEmpty()) Ui.add(card, Ui.text(c, "No items.", Ui.Text.SMALL), 0);
        return card;
    }
}
