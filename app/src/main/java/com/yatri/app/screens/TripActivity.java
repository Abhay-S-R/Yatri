package com.yatri.app.screens;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.Toast;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputLayout;
import com.yatri.app.api.ApiException;
import com.yatri.app.logic.Format;
import com.yatri.app.model.ChecklistItem;
import com.yatri.app.model.Trip;
import com.yatri.app.offline.SnapshotMeta;
import com.yatri.app.ui.BaseActivity;
import com.yatri.app.ui.TripRenderer;
import com.yatri.app.ui.Ui;

import java.util.HashSet;
import java.util.Set;

/** Live (online) trip: checklist toggles, own items, day editing and offline download. */
public class TripActivity extends BaseActivity implements TripRenderer.Listener {
    private static final String EXTRA_ID = "trip_id";

    private String tripId;
    private Trip trip;
    private TripRenderer renderer;
    private SnapshotMeta snapshot;
    private boolean downloading;
    private final Set<String> pendingToggles = new HashSet<>();

    public static void open(Context c, String tripId) {
        c.startActivity(new Intent(c, TripActivity.class).putExtra(EXTRA_ID, tripId));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        tripId = getIntent().getStringExtra(EXTRA_ID);
        setupPage("Trip", true);
    }

    @Override
    protected void onResume() {
        super.onResume();
        load(); // also refreshes after a day edit
    }

    private void load() {
        showLoading("Loading trip…");
        async(() -> {
            Object[] r = new Object[2];
            r[1] = offline().meta(tripId);
            r[0] = api().getTrip(tripId);
            return r;
        }, r -> {
            snapshot = (SnapshotMeta) r[1];
            show((Trip) r[0]);
        }, err -> {
            if (handleAuth(err)) {
                finish();
                return;
            }
            showError(message(err), this::load);
            if (err instanceof ApiException && ((ApiException) err).isNetwork()) {
                Ui.add(content, Ui.button(this, "Open downloaded copy", Ui.Variant.SECONDARY,
                        v -> OfflineTripActivity.open(this, tripId)));
            }
        });
    }

    private void show(Trip t) {
        trip = t;
        newPage();
        if (renderer == null) renderer = new TripRenderer(this, content, false, this);
        renderer.setHeader(offlineCard());
        renderer.render(trip);
    }

    private LinearLayout offlineCard() {
        LinearLayout card = Ui.card(this);
        Ui.add(card, Ui.text(this, "Offline copy", Ui.Text.LABEL), 2);
        Ui.add(card, Ui.text(this, snapshot == null
                ? "Download before you lose signal. Edits made later need a fresh download."
                : "Downloaded " + Format.dateTime(snapshot.downloadedAt)
                + ". Download again after editing to update it.", Ui.Text.SMALL), 6);
        MaterialButton btn = Ui.button(this, downloading ? "Downloading…"
                        : snapshot == null ? "Download for offline" : "Update offline copy",
                Ui.Variant.SECONDARY, v -> download());
        btn.setEnabled(!downloading);
        Ui.add(card, btn, 0);
        if (snapshot != null) {
            Ui.add(card, Ui.button(this, "View offline copy", Ui.Variant.GHOST,
                    v -> OfflineTripActivity.open(this, tripId)), 0);
        }
        return card;
    }

    private void rerender() {
        renderer.setHeader(offlineCard());
        renderer.render(trip);
    }

    private void download() {
        if (downloading) return;
        downloading = true;
        rerender();
        async(() -> offline().save(api().offlinePackJson(tripId)), meta -> {
            downloading = false;
            snapshot = meta;
            rerender();
            Toast.makeText(this, "Trip saved for offline use", Toast.LENGTH_SHORT).show();
        }, err -> {
            downloading = false;
            if (handleAuth(err)) return;
            rerender();
            String msg = err instanceof ApiException ? err.getMessage()
                    : "The download was incomplete, so nothing was saved. Please try again.";
            Toast.makeText(this, "Download failed: " + msg, Toast.LENGTH_LONG).show();
        });
    }

    // ---- TripRenderer.Listener -----------------------------------------------------

    @Override
    public void onToggle(ChecklistItem item, boolean checked, CheckBox box) {
        if (!pendingToggles.add(item.id)) return;
        box.setEnabled(false);
        boolean previous = item.checked;
        item.checked = checked; // optimistic
        async(() -> api().setChecked(tripId, item.id, checked), updated -> {
            pendingToggles.remove(item.id);
            item.checked = updated.checked;
            rerender();
        }, err -> {
            pendingToggles.remove(item.id);
            item.checked = previous; // roll back
            if (handleAuth(err)) return;
            rerender();
            Toast.makeText(this, "Couldn't update: " + message(err), Toast.LENGTH_LONG).show();
        });
    }

    @Override
    public void onAddItem(String label, TextInputLayout field, MaterialButton button) {
        button.setEnabled(false);
        async(() -> api().addChecklistItem(tripId, label), item -> {
            trip.checklist.add(item);
            rerender();
        }, err -> {
            button.setEnabled(true);
            if (handleAuth(err)) return;
            field.setError(message(err));
        });
    }

    @Override
    public void onDeleteItem(ChecklistItem item) {
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Remove item?")
                .setMessage("\"" + item.label + "\" will be removed from your list.")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Remove", (d, w) -> async(() -> {
                    api().deleteChecklistItem(tripId, item.id);
                    return true;
                }, ok -> {
                    trip.checklist.remove(item);
                    rerender();
                }, err -> {
                    if (handleAuth(err)) return;
                    Toast.makeText(this, "Couldn't remove: " + message(err), Toast.LENGTH_LONG).show();
                }))
                .show();
    }

    @Override
    public void onEditDay(int dayNo) {
        DayEditActivity.open(this, tripId, dayNo);
    }
}
