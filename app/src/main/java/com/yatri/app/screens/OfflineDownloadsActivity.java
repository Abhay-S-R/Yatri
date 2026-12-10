package com.yatri.app.screens;

import android.os.Bundle;
import android.widget.LinearLayout;

import com.yatri.app.R;
import com.yatri.app.logic.Format;
import com.yatri.app.offline.SnapshotMeta;
import com.yatri.app.ui.BaseActivity;
import com.yatri.app.ui.Ui;

import java.util.List;

/** Lists trips saved on this device; works with no network. */
public class OfflineDownloadsActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setupPage(getString(R.string.offline_downloads), true);
    }

    @Override
    protected void onResume() {
        super.onResume();
        load();
    }

    private void load() {
        showLoading("Loading downloads…");
        async(() -> offline().list(), this::render,
                err -> showError("Couldn't read downloads on this device.", this::load));
    }

    private void render(List<SnapshotMeta> list) {
        newPage();
        if (list.isEmpty()) {
            showEmpty("No downloads yet", "Open a trip and tap \"Download for offline\" before you "
                    + "travel.", null, null);
            return;
        }
        Ui.add(content, Ui.text(this, "Offline copies are read-only snapshots from when you "
                + "downloaded them.", Ui.Text.SMALL));
        for (SnapshotMeta s : list) {
            LinearLayout card = Ui.card(this);
            Ui.add(card, Ui.text(this, s.destinationName, Ui.Text.HEADING), 2);
            Ui.add(card, Ui.text(this, Format.date(s.startDate) + " – " + Format.date(s.endDate),
                    Ui.Text.SMALL), 2);
            Ui.add(card, Ui.text(this, "Downloaded " + Format.dateTime(s.downloadedAt), Ui.Text.SMALL), 8);
            LinearLayout row = Ui.row(this);
            row.addView(Ui.button(this, "Open", Ui.Variant.PRIMARY,
                    v -> OfflineTripActivity.open(this, s.tripId)));
            row.addView(Ui.button(this, "Delete", Ui.Variant.GHOST, v -> confirmDelete(s)));
            card.addView(row);
            Ui.add(content, card);
        }
    }

    private void confirmDelete(SnapshotMeta s) {
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Delete offline copy?")
                .setMessage("The trip stays in your account; only this device's copy is removed.")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Delete", (d, w) -> async(() -> {
                    offline().delete(s.tripId);
                    return true;
                }, ok -> load(), err -> showError("Couldn't delete.", this::load)))
                .show();
    }
}
