package com.medicalzone.app.auth;

import android.content.Intent;

import com.medicalzone.app.R;
import com.medicalzone.app.database.AlertsManager;
import com.medicalzone.app.database.GoogleSignInResult;
import com.medicalzone.app.database.LabManager;
import com.medicalzone.app.database.PatientDBHelper;
import com.medicalzone.app.models.LabTest;
import com.medicalzone.app.models.Patient;
import com.medicalzone.app.patient.PatientHomeActivity;
import com.medicalzone.app.patient.PatientProfileSetup;
import com.medicalzone.app.utils.Constants;
import com.medicalzone.app.utils.DateUtils;
import com.medicalzone.app.utils.ReportGenerator;
import com.medicalzone.app.utils.SessionManager;
import com.medicalzone.app.utils.UiUtils;
import com.medicalzone.app.utils.ValidationUtils;

import java.io.File;

/** Patient sign in and registration. */
public class PatientAuthActivity extends AuthBaseActivity {
    private PatientDBHelper db;

    @Override
    protected void setup() {
        db = new PatientDBHelper(this);
        setHeader(R.drawable.ic_person, R.color.tint_teal, R.color.tint_teal_bg);
    }

    @Override protected String loginTitle() { return "Welcome back"; }
    @Override protected String loginSubtitle() { return "Sign in to see your visits, orders and reports."; }
    @Override protected String registerTitle() { return "Create your account"; }
    @Override protected String registerSubtitle() { return "It takes less than a minute."; }

    @Override
    protected void onLogin() {
        if (!validateLogin()) return;
        Patient p = db.login(ValidationUtils.text(tilLoginEmail), ValidationUtils.text(tilLoginPassword));
        if (p == null) {
            tilLoginPassword.setError(db.isGoogleOnly(ValidationUtils.text(tilLoginEmail))
                    ? "This account uses Google. Tap Continue with Google below."
                    : "Email or password is incorrect");
            return;
        }
        session.login(SessionManager.ROLE_PATIENT, p.id, p.name);
        if (p.isProfileComplete()) {
            UiUtils.openFresh(this, PatientHomeActivity.class);
        } else {
            openSetup();
        }
    }

    @Override
    protected void onRegister() {
        if (!validateRegister()) return;
        String name = ValidationUtils.text(tilRegName);
        long id = db.register(name, ValidationUtils.text(tilRegEmail),
                ValidationUtils.text(tilRegPhone), ValidationUtils.text(tilRegPassword));
        if (id < 0) {
            tilRegEmail.setError("This email is already registered");
            return;
        }
        session.login(SessionManager.ROLE_PATIENT, id, name);
        new AlertsManager(this).add(SessionManager.ROLE_PATIENT, id, "Welcome to MedicalZone",
                "Your account is ready. Book a doctor, order medicines or chat with MZ Assistant anytime.");
        openSetup();
    }

    @Override
    protected void onGoogleAccount(GoogleAuthHelper.GoogleAccount account) {
        GoogleSignInResult r = db.signInWithGoogle(account.googleId, account.email, account.name, account.emailVerified);
        if (!r.ok()) {
            showGoogleError(r.error);
            return;
        }
        session.login(SessionManager.ROLE_PATIENT, r.id, r.name, SessionManager.PROVIDER_GOOGLE);
        if (r.created) {
            new AlertsManager(this).add(SessionManager.ROLE_PATIENT, r.id, "Welcome to MedicalZone",
                    "You signed up with Google. Add your phone, age and blood group to finish your profile.");
            openSetup();
            return;
        }
        if (r.linked) toast("Google is now linked to your account");
        Patient p = db.getById(r.id);
        if (p != null && p.isProfileComplete()) {
            UiUtils.openFresh(this, PatientHomeActivity.class);
        } else {
            openSetup();
        }
    }

    private void openSetup() {
        Intent i = new Intent(this, PatientProfileSetup.class);
        i.putExtra(Constants.EXTRA_FIRST_TIME, true);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(i);
        finish();
    }

    /** Gives a new patient one sample report so the PDF viewer can be explored right away. */
    public static void createWelcomeReport(android.content.Context context, Patient patient) {
        LabManager labs = new LabManager(context);
        if (labs.countReports(patient.id) > 0) return;
        LabTest cbc = labs.findByName("Complete Blood Count");
        if (cbc == null) return;
        try {
            String date = DateUtils.today();
            File f = ReportGenerator.generate(context, patient, cbc, date);
            labs.addReport(patient.id, "Sample report", cbc.name, date, f.getAbsolutePath());
        } catch (Exception ignored) {
            // A missing sample report never blocks registration.
        }
    }
}
