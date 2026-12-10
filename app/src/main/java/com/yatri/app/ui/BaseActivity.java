package com.yatri.app.ui;

import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

import com.google.android.material.appbar.MaterialToolbar;

import com.yatri.app.R;
import com.yatri.app.YatriApp;
import com.yatri.app.api.ApiClient;
import com.yatri.app.api.ApiException;
import com.yatri.app.auth.Session;
import com.yatri.app.offline.OfflineRepository;
import com.yatri.app.screens.LoginActivity;

import java.util.function.Consumer;

/**
 * Shared page scaffolding: a scrolling column (`content`), loading / empty / error states,
 * and background work that is dropped if the page changed or the activity is gone.
 */
public abstract class BaseActivity extends AppCompatActivity {
    protected ScrollView scroll;
    protected LinearLayout content;
    private int pageVersion = 0;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        WindowInsetsControllerCompat controller =
                WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        controller.setAppearanceLightStatusBars(false);
        controller.setAppearanceLightNavigationBars(true);
    }

    /** Builds the top status-bar scrim and MaterialToolbar, and wires it as the SupportActionBar. */
    protected LinearLayout buildChrome(String title, boolean showBack) {
        LinearLayout root = Ui.column(this);
        root.setBackgroundColor(Ui.color(this, R.color.bg));

        LinearLayout header = Ui.column(this);
        header.setBackgroundColor(Ui.color(this, R.color.primary_dark));

        MaterialToolbar toolbar = new MaterialToolbar(this);
        toolbar.setBackgroundColor(Ui.color(this, R.color.primary));
        toolbar.setTitleTextColor(Ui.color(this, R.color.on_primary));
        toolbar.setNavigationIconTint(Ui.color(this, R.color.on_primary));
        TypedValue tv = new TypedValue();
        int actionBarH = getTheme().resolveAttribute(android.R.attr.actionBarSize, tv, true)
                ? TypedValue.complexToDimensionPixelSize(tv.data, getResources().getDisplayMetrics())
                : Ui.dp(this, 56);
        toolbar.setMinimumHeight(actionBarH);
        header.addView(toolbar, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, actionBarH));

        ViewCompat.setOnApplyWindowInsetsListener(header, (v, windowInsets) -> {
            Insets bars = windowInsets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            v.setPadding(bars.left, bars.top, bars.right, 0);
            return windowInsets;
        });

        root.addView(header, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(title);
            getSupportActionBar().setDisplayHomeAsUpEnabled(showBack);
        }
        return root;
    }

    /** Builds the scrolling page container. Subclasses either set it as the content view
     *  (setupPage) or embed it (MainActivity). */
    protected ScrollView buildScroll() {
        scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(Ui.color(this, R.color.bg));
        content = Ui.column(this);
        int p = Ui.dp(this, 16);
        content.setPadding(p, p, p, Ui.dp(this, 32));
        scroll.addView(content);
        return scroll;
    }

    protected void setupPage(String title, boolean showBack) {
        LinearLayout root = buildChrome(title, showBack);
        ScrollView s = buildScroll();
        s.setClipToPadding(false);
        ViewCompat.setOnApplyWindowInsetsListener(s, (v, windowInsets) -> {
            Insets bars = windowInsets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            Insets ime = windowInsets.getInsets(WindowInsetsCompat.Type.ime());
            v.setPadding(bars.left, 0, bars.right, Math.max(bars.bottom, ime.bottom));
            return windowInsets;
        });
        root.addView(s, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        setContentView(root);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    /** Clears the page and invalidates pending callbacks for the previous page. */
    protected void newPage() {
        pageVersion++;
        content.removeAllViews();
        scroll.scrollTo(0, 0);
    }

    protected void showLoading(String message) {
        newPage();
        content.addView(Ui.loading(this, message));
    }

    protected void showError(String message, @Nullable Runnable retry) {
        newPage();
        LinearLayout box = Ui.column(this);
        box.setGravity(Gravity.CENTER_HORIZONTAL);
        Ui.add(box, Ui.banner(this, Ui.Tone.DANGER, "Something went wrong", message));
        if (retry != null) {
            Ui.add(box, Ui.button(this, "Try again", Ui.Variant.SECONDARY, v -> retry.run()));
        }
        content.addView(box);
    }

    protected void showEmpty(String title, String message, @Nullable String actionLabel,
                             @Nullable Runnable action) {
        newPage();
        LinearLayout card = Ui.card(this);
        Ui.add(card, Ui.text(this, title, Ui.Text.HEADING), 4);
        if (message != null) Ui.add(card, Ui.text(this, message, Ui.Text.SMALL), 8);
        if (actionLabel != null && action != null) {
            Ui.add(card, Ui.button(this, actionLabel, Ui.Variant.PRIMARY, v -> action.run()), 0);
        }
        content.addView(card);
    }

    /** Runs blocking work; results are ignored if the page was replaced or the screen closed. */
    protected <T> void async(Async.Task<T> task, Consumer<T> onOk, Consumer<Exception> onErr) {
        final int version = pageVersion;
        Async.run(task, new Async.Callback<T>() {
            @Override
            public void onSuccess(T value) {
                if (alive(version)) onOk.accept(value);
            }

            @Override
            public void onError(Exception e) {
                if (alive(version)) onErr.accept(e);
            }
        });
    }

    private boolean alive(int version) {
        return !isFinishing() && !isDestroyed() && version == pageVersion;
    }

    protected String message(Exception e) {
        if (e instanceof ApiException) return e.getMessage();
        return "Something went wrong. Please try again.";
    }

    /** If the error is an auth failure, send the user to sign in and return true. */
    protected boolean handleAuth(Exception e) {
        if (e instanceof ApiException && ((ApiException) e).isAuth()) {
            Intent i = new Intent(this, LoginActivity.class);
            i.putExtra(LoginActivity.EXTRA_EXPIRED, session().consumeExpired());
            startActivity(i);
            return true;
        }
        return false;
    }

    protected boolean isOffline() {
        ConnectivityManager cm = getSystemService(ConnectivityManager.class);
        if (cm == null) return false;
        Network n = cm.getActiveNetwork();
        NetworkCapabilities caps = n == null ? null : cm.getNetworkCapabilities(n);
        return caps == null || !caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET);
    }

    protected ApiClient api() {
        return YatriApp.get().api();
    }

    protected Session session() {
        return YatriApp.get().session();
    }

    protected OfflineRepository offline() {
        return YatriApp.get().offline();
    }

    protected static void setEnabledAll(View v, boolean enabled) {
        v.setEnabled(enabled);
        v.setAlpha(enabled ? 1f : 0.5f);
    }
}
