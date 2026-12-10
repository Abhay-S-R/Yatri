package com.yatri.app.ui;

import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.yatri.app.R;
import com.yatri.app.logic.Format;
import com.yatri.app.model.ChecklistItem;
import com.yatri.app.model.PermitDecision;

import java.util.List;
import java.util.Set;

/** Small design system: builds views from the color/spacing tokens so screens stay consistent. */
public final class Ui {
    private Ui() {}

    public enum Text { TITLE, HEADING, BODY, SMALL, LABEL }

    public enum Tone { INFO, WARNING, DANGER, SUCCESS }

    public enum Variant { PRIMARY, SECONDARY, DANGER, GHOST }

    public interface ChoiceListener {
        void onChanged(Set<String> selected);
    }

    public static final int MIN_TOUCH_DP = 48;

    public static int dp(Context c, int v) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, v, c.getResources().getDisplayMetrics()));
    }

    public static int color(Context c, int res) {
        return ContextCompat.getColor(c, res);
    }

    public static LinearLayout column(Context c) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }

    public static LinearLayout row(Context c) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.HORIZONTAL);
        l.setGravity(Gravity.CENTER_VERTICAL);
        return l;
    }

    /** Adds child with full width and a bottom gap. */
    public static <V extends View> V add(ViewGroup parent, V child, int gapDp) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(parent.getContext(), gapDp);
        parent.addView(child, lp);
        return child;
    }

    public static <V extends View> V add(ViewGroup parent, V child) {
        return add(parent, child, 12);
    }

    public static TextView text(Context c, String s, Text style) {
        TextView t = new TextView(c);
        t.setText(s);
        t.setTextColor(color(c, R.color.text));
        t.setLineSpacing(0, 1.15f);
        switch (style) {
            case TITLE:
                t.setTextSize(24);
                t.setTypeface(Typeface.DEFAULT_BOLD);
                break;
            case HEADING:
                t.setTextSize(18);
                t.setTypeface(Typeface.DEFAULT_BOLD);
                break;
            case BODY:
                t.setTextSize(15);
                break;
            case SMALL:
                t.setTextSize(13);
                t.setTextColor(color(c, R.color.muted));
                break;
            case LABEL:
                t.setTextSize(13);
                t.setTypeface(Typeface.DEFAULT_BOLD);
                t.setTextColor(color(c, R.color.muted));
                break;
        }
        return t;
    }

    public static GradientDrawable rounded(Context c, int fill, int stroke, int radiusDp) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(fill);
        g.setCornerRadius(dp(c, radiusDp));
        if (stroke != 0) g.setStroke(dp(c, 1), stroke);
        return g;
    }

    /** White rounded card with a border; children stack vertically with small gaps. */
    public static LinearLayout card(Context c) {
        LinearLayout l = column(c);
        int p = dp(c, 16);
        l.setPadding(p, p, p, p);
        l.setBackground(rounded(c, color(c, R.color.surface), color(c, R.color.border), 14));
        return l;
    }

    public static View banner(Context c, Tone tone, String title, String message) {
        int fg;
        int bg;
        switch (tone) {
            case WARNING:
                fg = color(c, R.color.warning);
                bg = color(c, R.color.warning_soft);
                break;
            case DANGER:
                fg = color(c, R.color.danger);
                bg = color(c, R.color.danger_soft);
                break;
            case SUCCESS:
                fg = color(c, R.color.success);
                bg = color(c, R.color.success_soft);
                break;
            default:
                fg = color(c, R.color.info);
                bg = color(c, R.color.info_soft);
        }
        LinearLayout box = column(c);
        int p = dp(c, 12);
        box.setPadding(p, p, p, p);
        box.setBackground(rounded(c, bg, fg, 10));
        TextView t = text(c, title, Text.BODY);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setTextColor(fg);
        box.addView(t);
        if (message != null && !message.isEmpty()) {
            TextView m = text(c, message, Text.SMALL);
            m.setTextColor(fg);
            box.addView(m);
        }
        box.setFocusable(true);
        box.setContentDescription(title + (message == null ? "" : ". " + message));
        return box;
    }

    public static MaterialButton button(Context c, String label, Variant v, View.OnClickListener l) {
        MaterialButton b = new MaterialButton(c);
        b.setText(label);
        b.setAllCaps(false);
        b.setMinHeight(dp(c, MIN_TOUCH_DP));
        b.setCornerRadius(dp(c, 10));
        b.setOnClickListener(l);
        switch (v) {
            case SECONDARY:
                b.setBackgroundTintList(ColorStateList.valueOf(color(c, R.color.primary_soft)));
                b.setTextColor(color(c, R.color.primary));
                break;
            case DANGER:
                b.setBackgroundTintList(ColorStateList.valueOf(color(c, R.color.danger_soft)));
                b.setTextColor(color(c, R.color.danger));
                break;
            case GHOST:
                b.setBackgroundTintList(ColorStateList.valueOf(Color.TRANSPARENT));
                b.setTextColor(color(c, R.color.primary));
                b.setStateListAnimator(null);
                b.setElevation(0);
                break;
            default:
                b.setBackgroundTintList(ColorStateList.valueOf(color(c, R.color.primary)));
                b.setTextColor(color(c, R.color.on_primary));
        }
        return b;
    }

    public static TextInputLayout field(Context c, String hint, String value, int inputType) {
        TextInputLayout til = new TextInputLayout(c);
        til.setHint(hint);
        TextInputEditText et = new TextInputEditText(til.getContext());
        et.setInputType(inputType);
        if (value != null) et.setText(value);
        til.addView(et, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return til;
    }

    public static TextInputLayout field(Context c, String hint, String value) {
        return field(c, hint, value, InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
    }

    public static String value(TextInputLayout til) {
        return til.getEditText() == null || til.getEditText().getText() == null
                ? "" : til.getEditText().getText().toString();
    }

    /** Chips for a single- or multi-select choice. `selected` is updated in place. */
    public static ChipGroup choices(Context c, String[] values, String[] labels, Set<String> selected,
                                    boolean single, ChoiceListener listener) {
        ChipGroup group = new ChipGroup(c);
        group.setSingleSelection(single);
        group.setSelectionRequired(single);
        int primary = color(c, R.color.primary);
        int surface = color(c, R.color.surface);
        ColorStateList bg = new ColorStateList(
                new int[][]{{android.R.attr.state_checked}, {}}, new int[]{primary, surface});
        ColorStateList fg = new ColorStateList(
                new int[][]{{android.R.attr.state_checked}, {}},
                new int[]{color(c, R.color.on_primary), color(c, R.color.text)});
        for (int i = 0; i < values.length; i++) {
            final String value = values[i];
            Chip chip = new Chip(c);
            chip.setText(labels == null ? Format.humanize(value) : labels[i]);
            chip.setCheckable(true);
            chip.setCheckedIconVisible(false);
            chip.setChipBackgroundColor(bg);
            chip.setTextColor(fg);
            chip.setChipStrokeWidth(dp(c, 1));
            chip.setChipStrokeColor(ColorStateList.valueOf(color(c, R.color.border)));
            chip.setChecked(selected.contains(value));
            chip.setOnCheckedChangeListener((btn, checked) -> {
                if (checked) {
                    if (single) selected.clear();
                    selected.add(value);
                } else {
                    selected.remove(value);
                }
                if (listener != null) listener.onChanged(selected);
            });
            group.addView(chip);
        }
        return group;
    }

    public static View loading(Context c, String message) {
        LinearLayout l = column(c);
        l.setGravity(Gravity.CENTER_HORIZONTAL);
        int p = dp(c, 32);
        l.setPadding(p, p, p, p);
        ProgressBar bar = new ProgressBar(c);
        bar.setIndeterminateTintList(ColorStateList.valueOf(color(c, R.color.primary)));
        l.addView(bar);
        TextView t = text(c, message, Text.SMALL);
        t.setGravity(Gravity.CENTER);
        t.setPadding(0, dp(c, 12), 0, 0);
        l.addView(t);
        return l;
    }

    public static void openUrl(Context c, String url) {
        c.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
    }

    /** Permit guidance with status, documents, steps, source and last-verified date. */
    public static View permitCard(Context c, PermitDecision p, boolean offline) {
        LinearLayout card = card(c);
        add(card, text(c, "Permits & entry", Text.HEADING), 8);
        Tone tone = p.isRequired() ? Tone.DANGER : p.isNotRequired() ? Tone.SUCCESS : Tone.WARNING;
        add(card, banner(c, tone, Format.permitLabel(p.status), p.explanation), 8);
        labelled(card, "Permit", p.permitName);
        labelled(card, "Issued by", p.issuingAuthority);
        labelled(card, "Documents", p.documents);
        labelled(card, "How to apply", p.steps);
        labelled(card, "Fee", p.feeNote);
        add(card, text(c, "Source: " + (p.sourceTitle == null ? "none on record" : p.sourceTitle)
                + "\nLast verified: " + (p.verifiedAt == null ? "not verified" : Format.date(p.verifiedAt)),
                Text.SMALL), 4);
        add(card, text(c, "Traveller type: " + Format.humanize(p.travellerCategory)
                + ". Yatri summarises official guidance; the issuing authority's decision is final.",
                Text.SMALL), 8);
        if (p.officialUrl != null) {
            if (offline) {
                add(card, text(c, p.officialUrl, Text.SMALL), 0);
            } else {
                add(card, button(c, "Open official portal", Variant.SECONDARY,
                        v -> openUrl(c, p.officialUrl)), 0);
            }
        }
        return card;
    }

    public static void labelled(LinearLayout parent, String label, String value) {
        if (value == null || value.isEmpty()) return;
        Context c = parent.getContext();
        add(parent, text(c, label, Text.LABEL), 0);
        add(parent, text(c, value, Text.BODY), 8);
    }

    public interface ToggleListener {
        void onToggle(ChecklistItem item, boolean checked, CheckBox box);
    }

    public interface ItemListener {
        void onItem(ChecklistItem item);
    }

    /** One checklist row: checkbox + label, reason and where the item came from. */
    public static View checklistRow(Context c, ChecklistItem item, boolean readOnly,
                                    ToggleListener onToggle, ItemListener onDelete) {
        LinearLayout row = row(c);
        row.setGravity(Gravity.TOP);
        row.setMinimumHeight(dp(c, MIN_TOUCH_DP));
        CheckBox box = new CheckBox(c);
        box.setChecked(item.checked);
        box.setEnabled(!readOnly && onToggle != null);
        box.setButtonTintList(ColorStateList.valueOf(color(c, R.color.primary)));
        box.setContentDescription(item.label);
        if (!readOnly && onToggle != null) {
            box.setOnCheckedChangeListener((b, checked) -> onToggle.onToggle(item, checked, box));
        }
        row.addView(box);

        LinearLayout texts = column(c);
        TextView label = text(c, item.label, Text.BODY);
        if (item.checked) label.setTextColor(color(c, R.color.muted));
        texts.addView(label);
        if (item.reason != null) texts.addView(text(c, item.reason, Text.SMALL));
        String src = "user".equals(item.sourceKind) ? "ADDED BY YOU"
                : "curated".equals(item.sourceKind) ? "VERIFIED DATA" : "RULE";
        TextView s = text(c, src, Text.SMALL);
        s.setTextSize(11);
        texts.addView(s);
        row.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        if (!readOnly && onDelete != null && item.isUserItem()) {
            MaterialButton del = button(c, "Remove", Variant.GHOST, v -> onDelete.onItem(item));
            del.setTextColor(color(c, R.color.danger));
            row.addView(del);
        }
        return row;
    }

    public static int countChecked(List<ChecklistItem> items) {
        int n = 0;
        for (ChecklistItem i : items) if (i.checked) n++;
        return n;
    }
}
