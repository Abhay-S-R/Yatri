package com.yatri.app.screens;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;
import com.yatri.app.BuildConfig;
import com.yatri.app.R;
import com.yatri.app.api.ApiException;
import com.yatri.app.logic.Format;
import com.yatri.app.model.DestinationSummary;
import com.yatri.app.model.TripSummary;
import com.yatri.app.offline.SnapshotMeta;
import com.yatri.app.ui.BaseActivity;
import com.yatri.app.ui.Ui;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Bottom-tab shell: Home, Explore, My trips, Profile. */
public class MainActivity extends BaseActivity {
    private BottomNavigationView nav;
    private int currentTab = R.id.nav_home;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        LinearLayout root = buildChrome("Yatri", false);
        ScrollView s = buildScroll();
        s.setClipToPadding(false);
        ViewCompat.setOnApplyWindowInsetsListener(s, (v, windowInsets) -> {
            Insets bars = windowInsets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            v.setPadding(bars.left, 0, bars.right, 0);
            return windowInsets;
        });
        root.addView(s, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        nav = new BottomNavigationView(this);
        nav.inflateMenu(R.menu.bottom_nav);
        ColorStateList tint = new ColorStateList(
                new int[][]{{android.R.attr.state_checked}, {}},
                new int[]{Ui.color(this, R.color.primary), Ui.color(this, R.color.muted)});
        nav.setItemIconTintList(tint);
        nav.setItemTextColor(tint);
        nav.setBackgroundColor(Ui.color(this, R.color.surface));
        nav.setOnItemSelectedListener(item -> {
            currentTab = item.getItemId();
            renderTab();
            return true;
        });
        ViewCompat.setOnApplyWindowInsetsListener(nav, (v, windowInsets) -> {
            Insets bars = windowInsets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            v.setPadding(bars.left, 0, bars.right, bars.bottom);
            return WindowInsetsCompat.CONSUMED;
        });
        root.addView(nav, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        setContentView(root);
    }

    @Override
    protected void onResume() {
        super.onResume();
        renderTab(); // refresh after sign-in, trip creation, downloads
    }

    private void selectTab(int id) {
        nav.setSelectedItemId(id);
    }

    private void renderTab() {
        if (currentTab == R.id.nav_explore) renderExplore();
        else if (currentTab == R.id.nav_trips) renderTrips();
        else if (currentTab == R.id.nav_profile) renderProfile();
        else renderHome();
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(currentTab == R.id.nav_explore ? "Explore"
                    : currentTab == R.id.nav_trips ? "My trips"
                    : currentTab == R.id.nav_profile ? "Profile" : "Yatri");
        }
    }

    private void openPlan() {
        startActivity(new Intent(this, session().isSignedIn() ? PlanTripActivity.class : LoginActivity.class));
    }

    // ---- Home ----------------------------------------------------------------------

    private void renderHome() {
        newPage();
        boolean offlineNow = isOffline();
        LinearLayout hero = Ui.column(this);
        int pad = Ui.dp(this, 22);
        hero.setPadding(pad, pad, pad, pad);
        GradientDrawable heroBg = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{Ui.color(this, R.color.primary), Ui.color(this, R.color.primary_dark)});
        heroBg.setCornerRadius(Ui.dp(this, 22));
        hero.setBackground(heroBg);

        TextView eyebrow = Ui.text(this, "THE ROAD LESS TRAVELLED", Ui.Text.LABEL);
        eyebrow.setTextColor(Ui.color(this, R.color.primary_soft));
        Ui.add(hero, eyebrow, 12);
        TextView headline = Ui.text(this, "Find your quiet corner of India.", Ui.Text.TITLE);
        headline.setTextSize(30);
        headline.setTextColor(Ui.color(this, R.color.on_primary));
        Ui.add(hero, headline, 8);
        TextView intro = Ui.text(this, "Thoughtful trips to offbeat places, with permit guidance, "
                + "a practical packing list and an offline copy for the journey.", Ui.Text.BODY);
        intro.setTextColor(Ui.color(this, R.color.on_primary));
        Ui.add(hero, intro, 18);
        MaterialButton plan = new MaterialButton(this);
        plan.setText(session().isSignedIn() ? "Plan your trip" : "Sign in to plan a trip");
        plan.setAllCaps(false);
        plan.setTextSize(15);
        plan.setTypeface(plan.getTypeface(), android.graphics.Typeface.BOLD);
        plan.setTextColor(Ui.color(this, R.color.primary_dark));
        plan.setMinHeight(Ui.dp(this, Ui.MIN_TOUCH_DP));
        plan.setPadding(Ui.dp(this, 18), 0, Ui.dp(this, 18), 0);
        plan.setCornerRadius(Ui.dp(this, 12));
        plan.setBackgroundTintList(ColorStateList.valueOf(Ui.color(this, R.color.surface)));
        plan.setInsetTop(0);
        plan.setInsetBottom(0);
        plan.setOnClickListener(v -> openPlan());
        plan.setContentDescription("Plan a trip with Yatri");
        Ui.add(hero, plan, 0);
        Ui.add(content, hero, 24);
        if (offlineNow) {
            Ui.add(content, Ui.banner(this, Ui.Tone.WARNING, "You're offline",
                    "Any trips saved on this device are available below."), 20);
        }

        Ui.add(content, Ui.text(this, "A little more prepared", Ui.Text.HEADING), 4);
        Ui.add(content, Ui.text(this, "Everything you need to travel thoughtfully.", Ui.Text.SMALL), 12);
        LinearLayout actions = Ui.row(this);
        actions.setGravity(Gravity.TOP);
        View discover = homeActionCard("Discover", "Researched places and permit notes",
                "Explore destinations", () -> selectTab(R.id.nav_explore));
        View prepare = homeActionCard("Get ready", "Plan a trip and build your checklist",
                "Start planning", this::openPlan);
        LinearLayout.LayoutParams actionLp = new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        actionLp.setMarginEnd(Ui.dp(this, 8));
        actions.addView(discover, actionLp);
        LinearLayout.LayoutParams prepareLp = new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        prepareLp.setMarginStart(Ui.dp(this, 8));
        actions.addView(prepare, prepareLp);
        Ui.add(content, actions, 20);

        Ui.add(content, Ui.text(this, "Travel at your own pace", Ui.Text.HEADING), 8);
        LinearLayout note = Ui.card(this);
        TextView noteTitle = Ui.text(this, "Built for the moments beyond signal", Ui.Text.BODY);
        noteTitle.setTypeface(noteTitle.getTypeface(), android.graphics.Typeface.BOLD);
        Ui.add(note, noteTitle, 4);
        Ui.add(note, Ui.text(this, "Save your trip on this device, then keep your itinerary and "
                + "guidance close when the network fades.", Ui.Text.SMALL), 0);
        Ui.add(content, note, 18);

        async(() -> offline().list(), snaps -> {
            if (snaps.isEmpty()) return;
            LinearLayout card = Ui.card(this);
            Ui.add(card, Ui.text(this, "Your offline trips", Ui.Text.HEADING), 4);
            Ui.add(card, Ui.text(this, "Ready whenever you are.", Ui.Text.SMALL), 8);
            for (SnapshotMeta s : snaps) {
                Ui.add(card, Ui.button(this, s.destinationName + " · " + Format.date(s.startDate),
                        Ui.Variant.GHOST, v -> OfflineTripActivity.open(this, s.tripId)), 0);
            }
            Ui.add(content, card);
        }, err -> { /* local read failure: nothing to show */ });
    }

    private View homeActionCard(String title, String description, String action, Runnable onClick) {
        LinearLayout card = Ui.card(this);
        card.setMinimumHeight(Ui.dp(this, 154));
        TextView heading = Ui.text(this, title, Ui.Text.HEADING);
        Ui.add(card, heading, 6);
        Ui.add(card, Ui.text(this, description, Ui.Text.SMALL), 12);
        TextView link = Ui.text(this, action, Ui.Text.LABEL);
        link.setTextColor(Ui.color(this, R.color.primary));
        Ui.add(card, link, 0);
        card.setClickable(true);
        card.setFocusable(true);
        card.setClipToOutline(true);
        TypedValue ripple = new TypedValue();
        if (getTheme().resolveAttribute(android.R.attr.selectableItemBackground, ripple, true)) {
            card.setForeground(getDrawable(ripple.resourceId));
        }
        card.setContentDescription(title + ". " + description + ". " + action);
        card.setOnClickListener(v -> onClick.run());
        return card;
    }

    // ---- Explore -------------------------------------------------------------------

    private void renderExplore() {
        showLoading("Loading destinations…");
        async(() -> api().listDestinations(), this::showDestinations,
                err -> showError(message(err), this::renderExplore));
    }

    private void showDestinations(List<DestinationSummary> list) {
        newPage();
        if (list.isEmpty()) {
            showEmpty("No destinations yet", "Check back soon.", "Refresh", this::renderExplore);
            return;
        }
        Ui.add(content, Ui.text(this, "Yatri covers " + list.size() + " researched destinations for "
                + "domestic Indian travellers.", Ui.Text.SMALL));
        for (DestinationSummary d : list) {
            LinearLayout card = Ui.card(this);
            Ui.add(card, Ui.text(this, d.name, Ui.Text.HEADING), 2);
            Ui.add(card, Ui.text(this, d.state + (d.district == null ? "" : " · " + d.district),
                    Ui.Text.SMALL), 6);
            android.widget.TextView overview = Ui.text(this, d.overview, Ui.Text.BODY);
            overview.setMaxLines(3);
            overview.setEllipsize(android.text.TextUtils.TruncateAt.END);
            Ui.add(card, overview, 6);
            Ui.add(card, Ui.text(this, "Best months: " + Format.months(d.bestMonths), Ui.Text.SMALL), 0);
            Ui.add(card, Ui.text(this, "Altitude: " + Format.altitude(d.altitudeM), Ui.Text.SMALL), 4);
            android.widget.TextView permit = Ui.text(this, Format.permitLabel(d.permitStatus), Ui.Text.LABEL);
            permit.setTextColor(Ui.color(this, R.color.primary));
            Ui.add(card, permit, 0);
            card.setClickable(true);
            card.setFocusable(true);
            card.setContentDescription("Open " + d.name);
            card.setOnClickListener(v -> DestinationActivity.open(this, d.id));
            Ui.add(content, card);
        }
    }

    // ---- My trips ------------------------------------------------------------------

    private static class TripsData {
        List<TripSummary> trips;
        Set<String> downloaded = new HashSet<>();
        List<SnapshotMeta> snapshots;
    }

    private void renderTrips() {
        if (!session().isSignedIn()) {
            showEmpty("Your trips", "Sign in to plan and save trips.", "Sign in",
                    () -> startActivity(new Intent(this, LoginActivity.class)));
            return;
        }
        showLoading("Loading your trips…");
        async(() -> {
            TripsData d = new TripsData();
            d.snapshots = offline().list();
            for (SnapshotMeta s : d.snapshots) d.downloaded.add(s.tripId);
            d.trips = api().listTrips();
            return d;
        }, this::showTrips, err -> {
            if (handleAuth(err)) {
                renderProfileOrSignedOut();
                return;
            }
            showError(message(err), this::renderTrips);
            if (err instanceof ApiException && ((ApiException) err).isNetwork()) {
                Ui.add(content, Ui.button(this, "Open downloaded trips", Ui.Variant.SECONDARY,
                        v -> startActivity(new Intent(this, OfflineDownloadsActivity.class))));
            }
        });
    }

    private void renderProfileOrSignedOut() {
        showEmpty("Your trips", "Sign in to plan and save trips.", "Sign in",
                () -> startActivity(new Intent(this, LoginActivity.class)));
    }

    private void showTrips(TripsData d) {
        newPage();
        if (d.trips.isEmpty()) {
            showEmpty("No trips yet", "Plan your first trip to a researched destination.",
                    "Plan a trip", this::openPlan);
            return;
        }
        Ui.add(content, Ui.banner(this, Ui.Tone.INFO,
                d.snapshots.size() + " trip(s) downloaded for offline", null));
        Ui.add(content, Ui.button(this, "Offline downloads", Ui.Variant.GHOST,
                v -> startActivity(new Intent(this, OfflineDownloadsActivity.class))));
        for (TripSummary t : d.trips) {
            LinearLayout card = Ui.card(this);
            Ui.add(card, Ui.text(this, t.destinationName, Ui.Text.HEADING), 2);
            Ui.add(card, Ui.text(this, Format.date(t.startDate) + " – " + Format.date(t.endDate),
                    Ui.Text.SMALL), 4);
            android.widget.TextView s = Ui.text(this, t.summary, Ui.Text.BODY);
            s.setMaxLines(2);
            s.setEllipsize(android.text.TextUtils.TruncateAt.END);
            Ui.add(card, s, 2);
            if (d.downloaded.contains(t.id)) {
                android.widget.TextView dl = Ui.text(this, "✓ Downloaded", Ui.Text.LABEL);
                dl.setTextColor(Ui.color(this, R.color.success));
                Ui.add(card, dl, 0);
            }
            card.setClickable(true);
            card.setFocusable(true);
            card.setContentDescription("Open trip to " + t.destinationName);
            card.setOnClickListener(v -> TripActivity.open(this, t.id));
            Ui.add(content, card);
        }
        Ui.add(content, Ui.button(this, "Plan another trip", Ui.Variant.SECONDARY, v -> openPlan()));
    }

    // ---- Profile -------------------------------------------------------------------

    private void renderProfile() {
        newPage();
        if (session().isSignedIn()) {
            Ui.add(content, Ui.button(this, "Sign out", Ui.Variant.DANGER, v -> signOut()));
        } else {
            Ui.add(content, Ui.button(this, "Sign in", Ui.Variant.PRIMARY,
                    v -> startActivity(new Intent(this, LoginActivity.class))));
        }
        LinearLayout about = Ui.card(this);
        Ui.add(about, Ui.text(this, "About Yatri's data", Ui.Text.HEADING), 6);
        Ui.add(about, Ui.text(this, "Permit, emergency, season and culture information comes from a "
                + "small, source-tracked dataset — not from AI. Anything we haven't verified is shown as "
                + "\"unknown — verify locally\", never as \"not required\".", Ui.Text.BODY), 6);
        Ui.add(about, Ui.text(this, "Itineraries are AI-generated suggestions; costs and times are "
                + "estimates. Supported traveller type: domestic Indian tourists.", Ui.Text.SMALL), 4);
        Ui.add(about, Ui.text(this, "Emergency (India): 112", Ui.Text.SMALL), 0);
        Ui.add(content, about);
        Ui.add(content, Ui.text(this, "API: " + com.yatri.app.YatriApp.get().apiBaseUrl(), Ui.Text.SMALL), 4);
        Ui.add(content, Ui.text(this, "Signing out also removes downloaded trips from this device.",
                Ui.Text.SMALL));
    }

    private void signOut() {
        async(() -> {
            offline().clearAll();
            return true;
        }, ok -> {
            session().clear();
            renderProfile();
        }, err -> {
            session().clear();
            renderProfile();
        });
    }
}
