package com.yatri.app.screens;

import android.app.DatePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputLayout;
import com.yatri.app.BuildConfig;
import com.yatri.app.R;
import com.yatri.app.logic.Format;
import com.yatri.app.logic.PlanFormValidator;
import com.yatri.app.model.DestinationSummary;
import com.yatri.app.model.TripRequest;
import com.yatri.app.ui.BaseActivity;
import com.yatri.app.ui.Ui;

import java.time.LocalDate;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class PlanTripActivity extends BaseActivity {
    private static final String EXTRA_DEST = "destination_id";
    private static final String[] GROUPS = {"solo", "couple", "family", "friends"};
    private static final String[] PACES = {"relaxed", "moderate", "packed"};
    private static final String[] INTERESTS =
            {"nature", "trekking", "culture", "religious_sites", "photography", "food", "adventure"};

    private final Set<String> destination = new HashSet<>();
    private final Set<String> group = new HashSet<>(Collections.singleton("solo"));
    private final Set<String> pace = new HashSet<>(Collections.singleton("moderate"));
    private final Set<String> interests = new LinkedHashSet<>(Collections.singleton("nature"));
    private String startDate;
    private String endDate;
    private String budgetText = "25000";
    private boolean submitting;
    private List<DestinationSummary> destinations;

    public static void open(Context c, String destinationId) {
        c.startActivity(new Intent(c, PlanTripActivity.class).putExtra(EXTRA_DEST, destinationId));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setupPage(getString(R.string.plan_trip), true);
        String pre = getIntent().getStringExtra(EXTRA_DEST);
        if (pre != null) destination.add(pre);
        LocalDate s = LocalDate.now().plusDays(14);
        startDate = s.toString();
        endDate = s.plusDays(3).toString();
        if (!session().isSignedIn()) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }
        load();
    }

    private void load() {
        showLoading("Loading destinations…");
        async(() -> api().listDestinations(), list -> {
            destinations = list;
            renderForm(null);
        }, err -> showError(message(err), this::load));
    }

    private void renderForm(Map<String, String> errors) {
        newPage();
        Ui.add(content, Ui.text(this, "Plan a trip", Ui.Text.TITLE), 4);
        Ui.add(content, Ui.text(this, "Trips up to " + BuildConfig.MAX_TRIP_DAYS + " days. You can edit "
                + "the itinerary afterwards.", Ui.Text.SMALL));

        Ui.add(content, Ui.text(this, "Destination", Ui.Text.LABEL), 4);
        String[] ids = new String[destinations.size()];
        String[] names = new String[destinations.size()];
        for (int i = 0; i < ids.length; i++) {
            ids[i] = destinations.get(i).id;
            names[i] = destinations.get(i).name;
        }
        Ui.add(content, Ui.choices(this, ids, names, destination, true, null), 2);
        fieldError(errors, PlanFormValidator.DESTINATION);

        Ui.add(content, Ui.text(this, "Dates", Ui.Text.LABEL), 4);
        LinearLayout dates = Ui.row(this);
        MaterialButton start = Ui.button(this, "Start: " + Format.date(startDate), Ui.Variant.SECONDARY,
                v -> pickDate(true));
        MaterialButton end = Ui.button(this, "End: " + Format.date(endDate), Ui.Variant.SECONDARY,
                v -> pickDate(false));
        LinearLayout.LayoutParams half = new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        half.rightMargin = Ui.dp(this, 8);
        dates.addView(start, half);
        dates.addView(end, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        Ui.add(content, dates, 2);
        Integer len = PlanFormValidator.tripLength(startDate, endDate);
        if (len != null && len > 0) Ui.add(content, Ui.text(this, len + " day(s)", Ui.Text.SMALL), 2);
        fieldError(errors, PlanFormValidator.START);
        fieldError(errors, PlanFormValidator.END);

        TextInputLayout budget = Ui.field(this, "Total budget (₹)", budgetText, InputType.TYPE_CLASS_NUMBER);
        if (errors != null) budget.setError(errors.get(PlanFormValidator.BUDGET));
        Ui.add(content, budget);
        budget.getEditText().addTextChangedListener(new android.text.TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b, int c) {}

            public void onTextChanged(CharSequence s, int a, int b, int c) {}

            public void afterTextChanged(android.text.Editable s) {
                budgetText = s.toString();
            }
        });

        Ui.add(content, Ui.text(this, "Who's travelling", Ui.Text.LABEL), 4);
        Ui.add(content, Ui.choices(this, GROUPS, null, group, true, null));
        Ui.add(content, Ui.text(this, "Pace", Ui.Text.LABEL), 4);
        Ui.add(content, Ui.choices(this, PACES, null, pace, true, null));
        Ui.add(content, Ui.text(this, "Interests (pick any)", Ui.Text.LABEL), 4);
        Ui.add(content, Ui.choices(this, INTERESTS, null, interests, false, null));

        Ui.add(content, Ui.button(this, "Generate itinerary", Ui.Variant.PRIMARY, v -> submit()));
        Ui.add(content, Ui.text(this, "The itinerary is AI-generated. Permits, packing and safety "
                + "information come from verified data, not AI.", Ui.Text.SMALL));
    }

    private void fieldError(Map<String, String> errors, String key) {
        if (errors == null || !errors.containsKey(key)) return;
        TextView t = Ui.text(this, errors.get(key), Ui.Text.SMALL);
        t.setTextColor(Ui.color(this, R.color.danger));
        Ui.add(content, t, 8);
    }

    private void pickDate(boolean isStart) {
        LocalDate current = PlanFormValidator.parseDate(isStart ? startDate : endDate);
        if (current == null) current = LocalDate.now();
        DatePickerDialog dlg = new DatePickerDialog(this, (view, y, m, d) -> {
            String picked = LocalDate.of(y, m + 1, d).toString();
            if (isStart) {
                startDate = picked;
                Integer len = PlanFormValidator.tripLength(startDate, endDate);
                if (len == null || len < 1) endDate = picked;
            } else {
                endDate = picked;
            }
            renderForm(null);
        }, current.getYear(), current.getMonthValue() - 1, current.getDayOfMonth());
        dlg.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
        dlg.show();
    }

    private void submit() {
        if (submitting) return;
        String destId = destination.isEmpty() ? null : destination.iterator().next();
        Map<String, String> errors = PlanFormValidator.validate(destId, startDate, endDate, budgetText,
                LocalDate.now(), BuildConfig.MAX_TRIP_DAYS);
        if (!errors.isEmpty()) {
            renderForm(errors);
            return;
        }
        TripRequest req = new TripRequest();
        req.destinationId = destId;
        req.startDate = startDate;
        req.endDate = endDate;
        req.budgetInr = PlanFormValidator.parseBudget(budgetText);
        req.groupType = group.iterator().next();
        req.pace = pace.iterator().next();
        req.interests.addAll(interests);

        submitting = true;
        showLoading("Building your itinerary… this can take up to a minute.");
        async(() -> api().generateTrip(req), trip -> {
            submitting = false;
            TripActivity.open(this, trip.id);
            finish();
        }, err -> {
            submitting = false;
            if (handleAuth(err)) {
                finish();
                return;
            }
            renderForm(null);
            content.addView(Ui.banner(this, Ui.Tone.DANGER, "Couldn't generate the trip", message(err)), 0);
        });
    }
}
