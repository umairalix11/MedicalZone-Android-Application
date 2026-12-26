package com.medicalzone.app.patient;

import com.medicalzone.app.utils.ProfilePhotos;
import com.medicalzone.app.utils.ProfilePhotoEditor;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import com.google.android.material.chip.ChipGroup;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputLayout;
import com.medicalzone.app.BaseActivity;
import com.medicalzone.app.R;
import com.medicalzone.app.auth.PatientAuthActivity;
import com.medicalzone.app.database.PatientDBHelper;
import com.medicalzone.app.models.Patient;
import com.medicalzone.app.utils.Constants;
import com.medicalzone.app.utils.UiUtils;
import com.medicalzone.app.utils.ValidationUtils;

/** First-run and edit screen for the patient's personal health profile. */
public class PatientProfileSetup extends BaseActivity {
    private final ProfilePhotoEditor photoEditor = new ProfilePhotoEditor(this);

    @Override protected void onResume() {
        super.onResume();
        photoEditor.refresh();
    }
    private PatientDBHelper db;
    private Patient patient;
    private boolean firstTime;

    private TextInputLayout tilName, tilPhone, tilAge, tilBlood, tilAllergies, tilAddress;
    private MaterialAutoCompleteTextView actBlood;
    private ChipGroup chipGender;
    private TextView avatar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_patient_profile_setup);
        firstTime = getIntent().getBooleanExtra(Constants.EXTRA_FIRST_TIME, false);
        setupToolbar(firstTime ? "Set up profile" : "Edit profile");

        db = new PatientDBHelper(this);
        patient = db.getById(userId());
        if (patient == null) {
            session.logout();
            finish();
            return;
        }

        avatar = findViewById(R.id.tvSetupAvatar);
        tilName = findViewById(R.id.tilSetupName);
        tilPhone = findViewById(R.id.tilSetupPhone);
        tilAge = findViewById(R.id.tilSetupAge);
        tilBlood = findViewById(R.id.tilSetupBlood);
        tilAllergies = findViewById(R.id.tilSetupAllergies);
        tilAddress = findViewById(R.id.tilSetupAddress);
        actBlood = findViewById(R.id.actSetupBlood);
        chipGender = findViewById(R.id.chipGender);

        actBlood.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, Constants.BLOOD_GROUPS));
        ValidationUtils.clearErrorsOnType(tilName, tilPhone, tilAge);

        ValidationUtils.setText(tilName, patient.name);
        ValidationUtils.setText(tilPhone, patient.phone);
        if (patient.age > 0) ValidationUtils.setText(tilAge, String.valueOf(patient.age));
        ValidationUtils.setText(tilAllergies, patient.allergies);
        ValidationUtils.setText(tilAddress, patient.address);
        if (!patient.bloodGroup.isEmpty()) actBlood.setText(patient.bloodGroup, false);
        if ("Female".equals(patient.gender)) chipGender.check(R.id.chipFemale);
        else if ("Other".equals(patient.gender)) chipGender.check(R.id.chipOther);
        else if ("Male".equals(patient.gender)) chipGender.check(R.id.chipMale);
        photoEditor.attach(avatar, ProfilePhotos.Role.PATIENT, patient.id, patient.name);

        // The avatar initials follow the name as it is typed.
        if (tilName.getEditText() != null) {
            tilName.getEditText().addTextChangedListener(new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
                @Override public void onTextChanged(CharSequence s, int a, int b, int c) { }
                @Override public void afterTextChanged(Editable s) {
                    photoEditor.setName(s.length() == 0 ? patient.name : s.toString());
                }
            });
        }

        findViewById(R.id.btnSaveProfile).setOnClickListener(v -> save());
    }

    private void save() {
        boolean ok = ValidationUtils.required(tilName, "Enter your name");
        ok &= ValidationUtils.phone(tilPhone);
        int age = ValidationUtils.intOf(ValidationUtils.text(tilAge), 0);
        if (age <= 0 || age > 120) {
            tilAge.setError("Enter an age between 1 and 120");
            ok = false;
        }
        int checked = chipGender.getCheckedChipId();
        if (checked == android.view.View.NO_ID) {
            snack("Pick a gender to continue");
            ok = false;
        }
        if (!ok) return;

        patient.name = ValidationUtils.text(tilName);
        patient.phone = ValidationUtils.text(tilPhone);
        patient.age = age;
        patient.gender = checked == R.id.chipFemale ? "Female" : checked == R.id.chipOther ? "Other" : "Male";
        patient.bloodGroup = actBlood.getText() == null ? "" : actBlood.getText().toString();
        patient.allergies = ValidationUtils.text(tilAllergies);
        patient.address = ValidationUtils.text(tilAddress);
        db.updateProfile(patient);
        session.setName(patient.name);

        if (firstTime) {
            PatientAuthActivity.createWelcomeReport(this, patient);
            UiUtils.openFresh(this, PatientHomeActivity.class);
        } else {
            toast("Profile updated");
            finish();
        }
    }
}
