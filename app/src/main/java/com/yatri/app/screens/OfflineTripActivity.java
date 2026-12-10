package com.yatri.app.screens;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.widget.LinearLayout;

import com.yatri.app.R;
import com.yatri.app.logic.Format;
import com.yatri.app.model.OfflinePack;
import com.yatri.app.offline.OfflineRepository;
import com.yatri.app.ui.BaseActivity;
import com.yatri.app.ui.TripRenderer;
import com.yatri.app.ui.Ui;

/** Read-only view of a downloaded trip; never touches the network. */
public class OfflineTripActivity extends BaseActivity {
    private static final String EXTRA_ID = "trip_id";
    private String tripId;

    public static void open(Context c, String tripId) {
        c.startActivity(new Intent(c, OfflineTripActivity.class).putExtra(EXTRA_ID, tripId));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        tripId = getIntent().getStringExtra(EXTRA_ID);
        setupPage(getString(R.string.offline_trip), true);
        load();
    }

    private void load() {
        showLoading("Opening offline copy…");
        async(() -> {
            OfflineRepository.Snapshot s = offline().get(tripId);
            if (s == null) throw new IllegalStateException("missing");
            return s;
        }, this::render, err -> showEmpty("Not available offline",
                "This trip hasn't been downloaded on this device, or the saved copy is damaged. "
                        + "Download it again when you're online.", null, null));
    }

    private void render(OfflineRepository.Snapshot snap) {
        newPage();
        OfflinePack p = snap.pack;
        LinearLayout header = Ui.column(this);
        Ui.add(header, Ui.banner(this, Ui.Tone.WARNING, "Offline copy (read-only)",
                "Saved " + Format.dateTime(snap.downloadedAt) + ". Changes made online after this "
                        + "aren't included."), 8);
        LinearLayout safety = Ui.card(this);
        Ui.add(safety, Ui.text(this, "Emergency & essentials", Ui.Text.HEADING), 8);
        Ui.labelled(safety, "Emergency", p.emergencyNumber);
        Ui.labelled(safety, "Nearest hospital", Format.orUnknown(p.nearestHospitalNote));
        Ui.labelled(safety, "ATM", Format.orUnknown(p.nearestAtmNote));
        Ui.labelled(safety, "Network", Format.orUnknown(p.networkNote));
        Ui.labelled(safety, "Road access", Format.orUnknown(p.roadAccessNote));
        Ui.labelled(safety, "How to reach", Format.orUnknown(p.howToReach));
        header.addView(safety);
        TripRenderer r = new TripRenderer(this, content, true, null);
        r.setHeader(header);
        r.render(p.trip);
    }
}
