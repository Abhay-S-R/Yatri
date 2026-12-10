package com.yatri.app.screens;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputLayout;
import com.yatri.app.ui.BaseActivity;
import com.yatri.app.ui.Ui;

public class LoginActivity extends BaseActivity {
    public static final String EXTRA_EXPIRED = "expired";

    private TextInputLayout email;
    private TextInputLayout password;
    private View errorBanner;
    private MaterialButton submit;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setupPage("Sign in", true);
        Ui.add(content, Ui.text(this, "Sign in", Ui.Text.TITLE));
        if (getIntent().getBooleanExtra(EXTRA_EXPIRED, false)) {
            Ui.add(content, Ui.banner(this, Ui.Tone.INFO, "Your session expired", "Please sign in again."));
        }
        email = Ui.add(content, Ui.field(this, "Email", "",
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS));
        password = Ui.add(content, Ui.field(this, "Password", "",
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD));
        submit = Ui.add(content, Ui.button(this, "Sign in", Ui.Variant.PRIMARY, v -> submit()));
        Ui.add(content, Ui.button(this, "Create an account", Ui.Variant.GHOST, v -> {
            startActivity(new Intent(this, RegisterActivity.class));
            finish();
        }));
    }

    private void showError(String msg) {
        if (errorBanner != null) content.removeView(errorBanner);
        errorBanner = Ui.banner(this, Ui.Tone.DANGER, msg, null);
        content.addView(errorBanner, content.indexOfChild(submit));
    }

    private void submit() {
        String e = Ui.value(email).trim();
        String p = Ui.value(password);
        if (e.isEmpty() || p.isEmpty()) {
            showError("Enter your email and password.");
            return;
        }
        submit.setEnabled(false);
        submit.setText("Signing in…");
        async(() -> api().login(e, p), token -> {
            session().signedIn(token);
            finish();
        }, err -> {
            submit.setEnabled(true);
            submit.setText("Sign in");
            showError(message(err));
        });
    }
}
