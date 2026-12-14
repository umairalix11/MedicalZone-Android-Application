package com.medicalzone.app.auth;

import android.text.InputType;
import android.view.View;

import com.medicalzone.app.R;
import com.medicalzone.app.admin.AdminDashboardActivity;
import com.medicalzone.app.database.AdminDBHelper;
import com.medicalzone.app.utils.SessionManager;
import com.medicalzone.app.utils.UiUtils;
import com.medicalzone.app.utils.ValidationUtils;

/** Administrator sign in. Admin accounts are not self-registered. */
public class AdminLoginActivity extends AuthBaseActivity {
    private AdminDBHelper db;

    @Override
    protected void setup() {
        db = new AdminDBHelper(this);
        setHeader(R.drawable.ic_shield, R.color.tint_violet, R.color.tint_violet_bg);
        tabs.setVisibility(View.GONE);
        tilLoginEmail.setHint("Username");
        tilLoginEmail.setStartIconDrawable(R.drawable.ic_person);
        if (tilLoginEmail.getEditText() != null) {
            tilLoginEmail.getEditText().setInputType(InputType.TYPE_CLASS_TEXT);
        }
        tvDemoHint.setVisibility(View.VISIBLE);
        tvDemoHint.setText("Demo admin: admin · admin123");
    }

    /** Admin accounts are created in the database only, so there's no Google option here. */
    @Override protected boolean googleEnabled() { return false; }

    @Override protected String loginTitle() { return "Admin console"; }
    @Override protected String loginSubtitle() { return "Manage doctors, patients and pharmacy stock."; }
    @Override protected String registerTitle() { return loginTitle(); }
    @Override protected String registerSubtitle() { return loginSubtitle(); }

    @Override
    protected void onLogin() {
        boolean ok = ValidationUtils.required(tilLoginEmail, "Enter your username");
        ok &= ValidationUtils.required(tilLoginPassword, "Enter your password");
        if (!ok) return;
        long id = db.login(ValidationUtils.text(tilLoginEmail), ValidationUtils.text(tilLoginPassword));
        if (id < 0) {
            tilLoginPassword.setError("Username or password is incorrect");
            return;
        }
        session.login(SessionManager.ROLE_ADMIN, id, db.getName(id));
        UiUtils.openFresh(this, AdminDashboardActivity.class);
    }

    @Override
    protected void onRegister() { }
}
