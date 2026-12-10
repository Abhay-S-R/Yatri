package com.yatri.app.screens;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.LinearLayout;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputLayout;
import com.yatri.app.logic.ActivityDraft;
import com.yatri.app.logic.DayEditor;
import com.yatri.app.logic.Format;
import com.yatri.app.model.Activity;
import com.yatri.app.model.Trip;
import com.yatri.app.model.TripDay;
import com.yatri.app.ui.BaseActivity;
import com.yatri.app.ui.Ui;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Edit one day's activities: add, edit, delete, reorder. Saves the whole day at once. */
public class DayEditActivity extends BaseActivity {
    private static final String EXTRA_TRIP = "trip_id";
    private static final String EXTRA_DAY = "day_no";

    private String tripId;
    private int dayNo;
    private TripDay day;
    private String base = "";
    private List<ActivityDraft> drafts = new ArrayList<>();
    private boolean saving;
    private String error;
    private int errorIndex = -1;

    public static void open(Context c, String tripId, int dayNo) {
        c.startActivity(new Intent(c, DayEditActivity.class)
                .putExtra(EXTRA_TRIP, tripId).putExtra(EXTRA_DAY, dayNo));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        tripId = getIntent().getStringExtra(EXTRA_TRIP);
        dayNo = getIntent().getIntExtra(EXTRA_DAY, 1);
        setupPage("Edit day " + dayNo, true);
        load();
    }

    private void load() {
        showLoading("Loading day…");
        async(() -> api().getTrip(tripId), (Trip t) -> {
            day = t.day(dayNo);
            if (day == null) {
                showError("This day doesn't exist on the trip.", null);
                return;
            }
            base = day.base == null ? "" : day.base;
            drafts = DayEditor.toDrafts(day.activities);
            render();
        }, err -> {
            if (handleAuth(err)) {
                finish();
                return;
            }
            showError(message(err), this::load);
        });
    }

    private static TextWatcher onChange(java.util.function.Consumer<String> f) {
        return new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b, int c) {}

            public void onTextChanged(CharSequence s, int a, int b, int c) {}

            public void afterTextChanged(Editable s) {
                f.accept(s.toString());
            }
        };
    }

    private void render() {
        newPage();
        Ui.add(content, Ui.text(this, "Day " + dayNo + " · " + Format.date(day.date), Ui.Text.TITLE), 8);
        if (error != null) {
            Ui.add(content, Ui.banner(this, Ui.Tone.DANGER,
                    errorIndex >= 0 ? "Activity " + (errorIndex + 1) + ": " + error : error, null));
        }
        TextInputLayout baseField = Ui.field(this, "Overnight base (optional)", base);
        baseField.getEditText().addTextChangedListener(onChange(s -> base = s));
        Ui.add(content, baseField);

        for (int i = 0; i < drafts.size(); i++) Ui.add(content, activityCard(i));
        if (drafts.isEmpty()) {
            Ui.add(content, Ui.text(this, "No activities. A free day is fine too.", Ui.Text.SMALL));
        }
        MaterialButton add = Ui.button(this, "Add activity", Ui.Variant.SECONDARY, v -> {
            drafts.add(new ActivityDraft());
            render();
        });
        add.setEnabled(drafts.size() < DayEditor.MAX_ACTIVITIES && !saving);
        Ui.add(content, add);
        MaterialButton save = Ui.button(this, saving ? "Saving…" : "Save day", Ui.Variant.PRIMARY,
                v -> save());
        save.setEnabled(!saving);
        Ui.add(content, save);
        Ui.add(content, Ui.button(this, "Cancel", Ui.Variant.GHOST, v -> finish()));
    }

    private LinearLayout activityCard(int i) {
        ActivityDraft d = drafts.get(i);
        LinearLayout card = Ui.card(this);
        Ui.add(card, Ui.text(this, "Activity " + (i + 1), Ui.Text.LABEL), 4);
        Set<String> tod = new HashSet<>(Collections.singleton(d.timeOfDay));
        Ui.add(card, Ui.choices(this, Activity.TIMES_OF_DAY, null, tod, true, s -> {
            if (!s.isEmpty()) d.timeOfDay = s.iterator().next();
        }), 4);
        card.addView(text("Title", d.title, InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES,
                s -> d.title = s));
        card.addView(text("Notes", d.description,
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE
                        | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES, s -> d.description = s));
        LinearLayout nums = Ui.row(this);
        LinearLayout.LayoutParams half = new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        half.rightMargin = Ui.dp(this, 8);
        nums.addView(text("Cost ₹ (estimate)", d.estCostInr, InputType.TYPE_CLASS_NUMBER,
                s -> d.estCostInr = s), half);
        nums.addView(text("Hours", d.estDurationHours,
                InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL,
                s -> d.estDurationHours = s),
                new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        Ui.add(card, nums, 4);

        LinearLayout actions = Ui.row(this);
        MaterialButton up = Ui.button(this, "Move up", Ui.Variant.GHOST, v -> {
            if (DayEditor.move(drafts, i, -1)) render();
        });
        up.setEnabled(i > 0);
        MaterialButton down = Ui.button(this, "Move down", Ui.Variant.GHOST, v -> {
            if (DayEditor.move(drafts, i, 1)) render();
        });
        down.setEnabled(i < drafts.size() - 1);
        MaterialButton del = Ui.button(this, "Delete", Ui.Variant.GHOST, v -> {
            drafts.remove(i);
            render();
        });
        del.setTextColor(Ui.color(this, com.yatri.app.R.color.danger));
        actions.addView(up);
        actions.addView(down);
        actions.addView(del);
        card.addView(actions);
        return card;
    }

    private TextInputLayout text(String hint, String value, int type, java.util.function.Consumer<String> f) {
        TextInputLayout til = Ui.field(this, hint, value, type);
        EditText et = til.getEditText();
        if (et != null) et.addTextChangedListener(onChange(f));
        return til;
    }

    private void save() {
        if (saving) return; // prevent double submit
        int bad = DayEditor.firstInvalid(drafts);
        if (bad >= 0) {
            error = DayEditor.validate(drafts.get(bad));
            errorIndex = bad;
            render();
            return;
        }
        error = null;
        errorIndex = -1;
        saving = true;
        render();
        List<Activity> acts = DayEditor.toActivities(drafts);
        async(() -> api().updateDay(tripId, dayNo, base, acts), trip -> {
            saving = false;
            finish(); // TripActivity reloads in onResume
        }, err -> {
            saving = false;
            if (handleAuth(err)) return;
            error = message(err);
            errorIndex = -1;
            render();
        });
    }
}
