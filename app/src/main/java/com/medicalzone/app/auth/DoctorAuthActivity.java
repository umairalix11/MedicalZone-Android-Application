package com.medicalzone.app.auth;

import android.content.Intent;
import android.view.View;
import android.widget.ArrayAdapter;

import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.medicalzone.app.R;
import com.medicalzone.app.database.AlertsManager;
import com.medicalzone.app.database.DoctorDBHelper;
import com.medicalzone.app.database.GoogleSignInResult;
import com.medicalzone.app.doctor.DoctorDashboard;
import com.medicalzone.app.doctor.DoctorProfileSetup;
import com.medicalzone.app.models.Doctor;
import com.medicalzone.app.utils.Constants;
import com.medicalzone.app.utils.SessionManager;
import com.medicalzone.app.utils.UiUtils;
import com.medicalzone.app.utils.ValidationUtils;

/** Physician sign in and registration (new accounts await admin verification). */
public class DoctorAuthActivity extends AuthBaseActivity {
    private DoctorDBHelper db;
    private MaterialAutoCompleteTextView specialization;

    @Override
    protected void setup() {
        db = new DoctorDBHelper(this);
        setHeader(R.drawable.ic_medical, R.color.tint_blue, R.color.tint_blue_bg);
        tilRegSpecialization.setVisibility(View.VISIBLE);
        specialization = findViewById(R.id.actRegSpecialization);
        specialization.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, Constants.SPECIALIZATIONS));
        specialization.setOnItemClickListener((p, v, pos, id) -> tilRegSpecialization.setError(null));
        tvDemoHint.setVisibility(View.VISIBLE);
        tvDemoHint.setText("Demo doctor: ayesha@medicalzone.pk · doctor123");
    }

    @Override protected String loginTitle() { return "Doctor sign in"; }
    @Override protected String loginSubtitle() { return "Your appointment queue is waiting."; }
    @Override protected String registerTitle() { return "Join as a doctor"; }
    @Override protected String registerSubtitle() { return "An administrator verifies new doctors before patients can book them."; }

    @Override
    protected void onLogin() {
        if (!validateLogin()) return;
        Doctor d = db.login(ValidationUtils.text(tilLoginEmail), ValidationUtils.text(tilLoginPassword));
        if (d == null) {
            tilLoginPassword.setError(db.isGoogleOnly(ValidationUtils.text(tilLoginEmail))
                    ? "This account uses Google. Tap Continue with Google below."
                    : "Email or password is incorrect");
            return;
        }
        session.login(SessionManager.ROLE_DOCTOR, d.id, d.name);
        if (d.isProfileComplete()) {
            UiUtils.openFresh(this, DoctorDashboard.class);
        } else {
            openSetup();
        }
    }

    @Override
    protected void onRegister() {
        boolean ok = validateRegister();
        String spec = specialization.getText() == null ? "" : specialization.getText().toString();
        if (spec.isEmpty()) {
            tilRegSpecialization.setError("Pick your specialization");
            ok = false;
        }
        if (!ok) return;
        String name = ValidationUtils.text(tilRegName);
        long id = db.register(name, ValidationUtils.text(tilRegEmail), ValidationUtils.text(tilRegPhone),
                ValidationUtils.text(tilRegPassword), spec);
        if (id < 0) {
            tilRegEmail.setError("This email is already registered");
            return;
        }
        session.login(SessionManager.ROLE_DOCTOR, id, name);
        new AlertsManager(this).add(SessionManager.ROLE_DOCTOR, id, "Verification pending",
                "An administrator will verify your account. You'll appear in the doctor directory once approved.");
        openSetup();
    }

    @Override
    protected String googleNote(boolean login) {
        return login ? "Signed up with Google before? Pick the same account."
                : "New doctors joining with Google still need admin verification.";
    }

    @Override
    protected void onGoogleAccount(GoogleAuthHelper.GoogleAccount account) {
        GoogleSignInResult r = db.signInWithGoogle(account.googleId, account.email, account.name, account.emailVerified);
        if (!r.ok()) {
            showGoogleError(r.error);
            return;
        }
        session.login(SessionManager.ROLE_DOCTOR, r.id, r.name, SessionManager.PROVIDER_GOOGLE);
        if (r.created) {
            new AlertsManager(this).add(SessionManager.ROLE_DOCTOR, r.id, "Verification pending",
                    "You joined with Google. Finish your profile; an administrator will verify your account "
                            + "before patients can book you.");
            openSetup();
            return;
        }
        if (r.linked) toast("Google is now linked to your account");
        Doctor d = db.getById(r.id);
        if (d != null && d.isProfileComplete()) {
            UiUtils.openFresh(this, DoctorDashboard.class);
        } else {
            openSetup();
        }
    }

    private void openSetup() {
        Intent i = new Intent(this, DoctorProfileSetup.class);
        i.putExtra(Constants.EXTRA_FIRST_TIME, true);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(i);
        finish();
    }
}
