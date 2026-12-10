package com.yatri.app.screens;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.util.Patterns;
import android.view.View;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputLayout;
import com.yatri.app.ui.BaseActivity;
import com.yatri.app.ui.Ui;

public class RegisterActivity extends BaseActivity {
    private TextInputLayout email;
    private TextInputLayout password;
    private TextInputLayout confirm;
    private View errorBanner;
    private MaterialButton submit;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setupPage("Create account", true);
        Ui.add(content, Ui.text(this, "Create account", Ui.Text.TITLE), 4);
        Ui.add(content, Ui.text(this, "We only store your email and a hashed password, to keep your "
                + "trips private to you.", Ui.Text.SMALL));
        int pw = InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD;
        email = Ui.add(content, Ui.field(this, "Email", "",
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS));
        password = Ui.add(content, Ui.field(this, "Password (8+ characters)", "", pw));
        confirm = Ui.add(content, Ui.field(this, "Confirm password", "", pw));
        submit = Ui.add(content, Ui.button(this, "Create account", Ui.Variant.PRIMARY, v -> submit()));
        Ui.add(content, Ui.button(this, "I already have an account", Ui.Variant.GHOST, v -> {
            startActivity(new Intent(this, LoginActivity.class));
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
        if (!Patterns.EMAIL_ADDRESS.matcher(e).matches()) {
            showError("Enter a valid email.");
            return;
        }
        if (p.length() < 8) {
            showError("Password must be at least 8 characters.");
            return;
        }
        if (!p.equals(Ui.value(confirm))) {
            showError("Passwords do not match.");
            return;
        }
        submit.setEnabled(false);
        submit.setText("Creating account…");
        async(() -> {
            api().register(e, p);
            return api().login(e, p);
        }, token -> {
            session().signedIn(token);
            finish();
        }, err -> {
            submit.setEnabled(true);
            submit.setText("Create account");
            showError(message(err));
        });
    }
}
