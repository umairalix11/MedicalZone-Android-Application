package com.medicalzone.app.auth;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.ColorRes;
import androidx.annotation.DrawableRes;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.textfield.TextInputLayout;
import com.medicalzone.app.BaseActivity;
import com.medicalzone.app.R;
import com.medicalzone.app.utils.UiUtils;
import com.medicalzone.app.utils.ValidationUtils;

/** Shared login / register form with a segmented tab switcher. */
public abstract class AuthBaseActivity extends BaseActivity {
    protected TextInputLayout tilLoginEmail, tilLoginPassword;
    protected TextInputLayout tilRegName, tilRegEmail, tilRegPhone, tilRegPassword, tilRegConfirm, tilRegSpecialization;
    protected MaterialButton btnLogin, btnRegister;
    protected TabLayout tabs;
    protected TextView tvTitle, tvSubtitle, tvDemoHint;
    protected MaterialButton btnGoogle;
    protected TextView tvGoogleNote;
    private View formLogin, formRegister, googleBlock;
    private ProgressBar progressGoogle;
    private GoogleAuthHelper google;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_auth);

        findViewById(R.id.btnBack).setOnClickListener(v -> getOnBackPressedDispatcher().onBackPressed());
        tvTitle = findViewById(R.id.tvAuthTitle);
        tvSubtitle = findViewById(R.id.tvAuthSubtitle);
        tvDemoHint = findViewById(R.id.tvDemoHint);
        tabs = findViewById(R.id.tabsAuth);
        formLogin = findViewById(R.id.formLogin);
        formRegister = findViewById(R.id.formRegister);

        tilLoginEmail = findViewById(R.id.tilLoginEmail);
        tilLoginPassword = findViewById(R.id.tilLoginPassword);
        tilRegName = findViewById(R.id.tilRegName);
        tilRegEmail = findViewById(R.id.tilRegEmail);
        tilRegPhone = findViewById(R.id.tilRegPhone);
        tilRegPassword = findViewById(R.id.tilRegPassword);
        tilRegConfirm = findViewById(R.id.tilRegConfirm);
        tilRegSpecialization = findViewById(R.id.tilRegSpecialization);
        btnLogin = findViewById(R.id.btnLogin);
        btnRegister = findViewById(R.id.btnRegister);
        googleBlock = findViewById(R.id.googleBlock);
        btnGoogle = findViewById(R.id.btnGoogle);
        tvGoogleNote = findViewById(R.id.tvGoogleNote);
        progressGoogle = findViewById(R.id.progressGoogle);
        btnGoogle.setIconTint(null); // keep the four Google colours

        ValidationUtils.clearErrorsOnType(tilLoginEmail, tilLoginPassword, tilRegName, tilRegEmail,
                tilRegPhone, tilRegPassword, tilRegConfirm);

        tabs.addTab(tabs.newTab().setText("Sign in"));
        tabs.addTab(tabs.newTab().setText("Create account"));
        tabs.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override public void onTabSelected(TabLayout.Tab tab) { showForm(tab.getPosition() == 0); }
            @Override public void onTabUnselected(TabLayout.Tab tab) { }
            @Override public void onTabReselected(TabLayout.Tab tab) { }
        });

        btnLogin.setOnClickListener(v -> {
            UiUtils.hideKeyboard(this);
            onLogin();
        });
        btnRegister.setOnClickListener(v -> {
            UiUtils.hideKeyboard(this);
            onRegister();
        });
        setup();
        if (googleEnabled()) {
            google = new GoogleAuthHelper(this);
            btnGoogle.setOnClickListener(v -> startGoogle());
        } else {
            googleBlock.setVisibility(View.GONE);
        }
        showForm(true);
    }

    @Override
    protected void onDestroy() {
        if (google != null) google.cancel();
        super.onDestroy();
    }

    // ---------- Continue with Google ----------

    /** Admins override this to hide the Google button (admin accounts are not self-service). */
    protected boolean googleEnabled() { return true; }

    /** Called with the account the user picked. Patient and doctor screens find or create the user. */
    protected void onGoogleAccount(GoogleAuthHelper.GoogleAccount account) { }

    private void startGoogle() {
        UiUtils.hideKeyboard(this);
        if (!GoogleAuthHelper.isConfigured(this)) {
            new MaterialAlertDialogBuilder(this)
                    .setTitle("Google sign-in isn't set up yet")
                    .setMessage("Add a Web OAuth client ID to res/values/strings.xml (google_web_client_id). "
                            + "Steps are in GOOGLE_SIGNIN_SETUP.md. Email and password sign-in works as usual.")
                    .setPositiveButton("OK", null)
                    .show();
            return;
        }
        setGoogleLoading(true);
        google.signIn(new GoogleAuthHelper.Callback() {
            @Override
            public void onSuccess(GoogleAuthHelper.GoogleAccount account) {
                setGoogleLoading(false);
                onGoogleAccount(account);
            }

            @Override
            public void onCancelled() {
                setGoogleLoading(false);
            }

            @Override
            public void onError(String message) {
                setGoogleLoading(false);
                showGoogleError(message);
            }
        });
    }

    private void setGoogleLoading(boolean loading) {
        btnGoogle.setEnabled(!loading);
        btnLogin.setEnabled(!loading);
        btnRegister.setEnabled(!loading);
        btnGoogle.setText(loading ? "Connecting to Google..." : "Continue with Google");
        progressGoogle.setVisibility(loading ? View.VISIBLE : View.GONE);
    }

    protected void showGoogleError(String message) {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Couldn't continue with Google")
                .setMessage(message)
                .setPositiveButton("OK", null)
                .show();
    }

    /** Caption under the Google button; doctors add a verification note. */
    protected String googleNote(boolean login) {
        return login ? "Signed up with Google before? Pick the same account."
                : "No password needed. We use your Google name and email.";
    }

    protected void setHeader(@DrawableRes int icon, @ColorRes int tint, @ColorRes int bg) {
        ImageView iv = findViewById(R.id.authIcon);
        iv.setImageResource(icon);
        UiUtils.tintIcon(iv, tint);
        UiUtils.tintBackground(findViewById(R.id.authIconWrap), bg);
    }

    private void showForm(boolean login) {
        View show = login ? formLogin : formRegister;
        View hide = login ? formRegister : formLogin;
        hide.setVisibility(View.GONE);
        show.setVisibility(View.VISIBLE);
        show.setAlpha(0f);
        show.setTranslationY(UiUtils.dp(this, 12));
        show.animate().alpha(1f).translationY(0f).setDuration(260).start();
        tvTitle.setText(login ? loginTitle() : registerTitle());
        tvSubtitle.setText(login ? loginSubtitle() : registerSubtitle());
        tvGoogleNote.setText(googleNote(login));
    }

    /** Validates the shared register fields. */
    protected boolean validateRegister() {
        boolean ok = ValidationUtils.required(tilRegName, "Enter your name");
        ok &= ValidationUtils.email(tilRegEmail);
        ok &= ValidationUtils.phone(tilRegPhone);
        ok &= ValidationUtils.password(tilRegPassword);
        if (!ValidationUtils.text(tilRegPassword).equals(ValidationUtils.text(tilRegConfirm))) {
            tilRegConfirm.setError("Passwords don't match");
            ok = false;
        }
        return ok;
    }

    protected boolean validateLogin() {
        boolean ok = ValidationUtils.email(tilLoginEmail);
        ok &= ValidationUtils.required(tilLoginPassword, "Enter your password");
        return ok;
    }

    protected abstract void setup();
    protected abstract String loginTitle();
    protected abstract String loginSubtitle();
    protected abstract String registerTitle();
    protected abstract String registerSubtitle();
    protected abstract void onLogin();
    protected abstract void onRegister();
}
