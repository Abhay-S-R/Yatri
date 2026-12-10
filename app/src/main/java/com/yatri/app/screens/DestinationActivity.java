package com.yatri.app.screens;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.yatri.app.R;
import com.yatri.app.logic.Format;
import com.yatri.app.model.CultureCard;
import com.yatri.app.model.DestinationDetail;
import com.yatri.app.model.SourceRef;
import com.yatri.app.ui.BaseActivity;
import com.yatri.app.ui.Ui;

public class DestinationActivity extends BaseActivity {
    private static final String EXTRA_ID = "destination_id";
    private String id;

    public static void open(Context c, String destinationId) {
        c.startActivity(new Intent(c, DestinationActivity.class).putExtra(EXTRA_ID, destinationId));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        id = getIntent().getStringExtra(EXTRA_ID);
        setupPage("Destination", true);
        load();
    }

    @Override
    protected void onRestart() {
        super.onRestart();
        load(); // sign-in state may have changed (plan button label)
    }

    private void load() {
        showLoading("Loading…");
        async(() -> api().getDestination(id), this::render, err -> showError(message(err), this::load));
    }

    private void render(DestinationDetail d) {
        newPage();
        if (getSupportActionBar() != null) getSupportActionBar().setTitle(d.name);
        Ui.add(content, Ui.text(this, d.name, Ui.Text.TITLE), 2);
        Ui.add(content, Ui.text(this, d.state
                + (d.district == null ? "" : " · " + d.district + " district")
                + (d.accessPoint == null ? "" : " · " + d.accessPoint), Ui.Text.SMALL));
        if (!"approved".equals(d.reviewStatus)) {
            Ui.add(content, Ui.banner(this, Ui.Tone.INFO, "Some details are awaiting review",
                    "Values marked approximate or indicative should be checked locally before you travel."));
        }
        Ui.add(content, Ui.text(this, d.overview, Ui.Text.BODY));
        boolean signedIn = session().isSignedIn();
        Ui.add(content, Ui.button(this, signedIn ? "Plan a trip here" : "Sign in to plan a trip",
                Ui.Variant.PRIMARY, v -> {
                    if (session().isSignedIn()) PlanTripActivity.open(this, d.id);
                    else startActivity(new Intent(this, LoginActivity.class));
                }));

        Ui.add(content, Ui.permitCard(this, d.permit, false));

        LinearLayout reach = Ui.card(this);
        Ui.add(reach, Ui.text(this, "Getting there & season", Ui.Text.HEADING), 8);
        Ui.labelled(reach, "How to reach", Format.orUnknown(d.howToReach));
        Ui.labelled(reach, "Road / access", Format.orUnknown(d.roadAccessNote));
        Ui.labelled(reach, "Best months", Format.months(d.bestMonths));
        Ui.labelled(reach, "Monsoon months", Format.months(d.monsoonMonths));
        Ui.labelled(reach, "Altitude", d.altitudeM == null ? Format.UNKNOWN
                : "~" + d.altitudeM + " m. " + (d.altitudeNote == null ? "" : d.altitudeNote));
        Ui.add(content, reach);

        LinearLayout safety = Ui.card(this);
        Ui.add(safety, Ui.text(this, "Practical & safety", Ui.Text.HEADING), 8);
        Ui.labelled(safety, "Emergency", d.emergencyNumber + " (national emergency number)");
        Ui.labelled(safety, "Mobile network", Format.networkLabel(d.networkQuality)
                + (d.networkNote == null ? "" : ". " + d.networkNote));
        Ui.labelled(safety, "Nearest hospital", Format.orUnknown(d.nearestHospitalNote));
        Ui.labelled(safety, "ATM", Format.orUnknown(d.nearestAtmNote));
        Ui.labelled(safety, "Fuel", Format.orUnknown(d.nearestFuelNote));
        Ui.add(content, safety);

        if (!d.cultureCards.isEmpty()) {
            LinearLayout culture = Ui.card(this);
            Ui.add(culture, Ui.text(this, "Culture & etiquette", Ui.Text.HEADING), 8);
            for (CultureCard c : d.cultureCards) {
                TextView t = Ui.text(this, c.title, Ui.Text.BODY);
                t.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
                Ui.add(culture, t, 2);
                Ui.add(culture, Ui.text(this, c.body, Ui.Text.BODY), 2);
                String meta = (c.source == null ? "" : "Source: " + c.source.publisher)
                        + ("approved".equals(c.reviewStatus) ? "" : " · pending community review");
                Ui.add(culture, Ui.text(this, meta, Ui.Text.SMALL), 10);
            }
            Ui.add(content, culture);
        }

        LinearLayout sources = Ui.card(this);
        Ui.add(sources, Ui.text(this, "Sources", Ui.Text.HEADING), 8);
        for (SourceRef s : d.sources) {
            TextView link = Ui.text(this, s.title + " — " + s.publisher + " (checked "
                    + Format.date(s.retrievedAt) + ")", Ui.Text.SMALL);
            link.setTextColor(Ui.color(this, R.color.info));
            link.setPadding(0, Ui.dp(this, 6), 0, Ui.dp(this, 6));
            link.setOnClickListener(v -> Ui.openUrl(this, s.url));
            Ui.add(sources, link, 0);
        }
        Ui.add(sources, Ui.text(this, "Data version " + d.seedVersion
                + ". Map data © OpenStreetMap contributors.", Ui.Text.SMALL), 0);
        Ui.add(content, sources);
    }
}
