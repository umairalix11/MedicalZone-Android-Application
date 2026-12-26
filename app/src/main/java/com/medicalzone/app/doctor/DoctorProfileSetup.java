package com.medicalzone.app.doctor;

import com.medicalzone.app.utils.ProfilePhotos;
import com.medicalzone.app.utils.ProfilePhotoEditor;
import android.os.Bundle;
import android.widget.ArrayAdapter;

import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputLayout;
import com.medicalzone.app.BaseActivity;
import com.medicalzone.app.R;
import com.medicalzone.app.database.DoctorDBHelper;
import com.medicalzone.app.models.Doctor;
import com.medicalzone.app.utils.Constants;
import com.medicalzone.app.utils.UiUtils;
import com.medicalzone.app.utils.ValidationUtils;

/** Credentials, specialization, fee and bio for the physician's public profile. */
public class DoctorProfileSetup extends BaseActivity {
    private final ProfilePhotoEditor photoEditor = new ProfilePhotoEditor(this);

    @Override protected void onResume() {
        super.onResume();
        photoEditor.refresh();
    }
    private DoctorDBHelper db;
    private Doctor doctor;
    private boolean firstTime;
    private TextInputLayout tilName, tilPhone, tilSpec, tilQualification, tilExperience, tilFee, tilHospital, tilAbout;
    private MaterialAutoCompleteTextView actSpec;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_doctor_profile_setup);
        firstTime = getIntent().getBooleanExtra(Constants.EXTRA_FIRST_TIME, false);
        setupToolbar(firstTime ? "Set up your practice" : "Edit profile");

        db = new DoctorDBHelper(this);
        doctor = db.getById(userId());
        if (doctor == null) {
            session.logout();
            finish();
            return;
        }

        tilName = findViewById(R.id.tilDocName);
        tilPhone = findViewById(R.id.tilDocPhone);
        tilSpec = findViewById(R.id.tilDocSpecialization);
        tilQualification = findViewById(R.id.tilDocQualification);
        tilExperience = findViewById(R.id.tilDocExperience);
        tilFee = findViewById(R.id.tilDocFee);
        tilHospital = findViewById(R.id.tilDocHospital);
        tilAbout = findViewById(R.id.tilDocAbout);
        actSpec = findViewById(R.id.actDocSpecialization);
        actSpec.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, Constants.SPECIALIZATIONS));
        ValidationUtils.clearErrorsOnType(tilName, tilPhone, tilQualification, tilExperience, tilFee, tilHospital);

        photoEditor.attach(findViewById(R.id.tvDoctorSetupAvatar), ProfilePhotos.Role.DOCTOR, doctor.id, doctor.name);
        ValidationUtils.setText(tilName, doctor.name);
        ValidationUtils.setText(tilPhone, doctor.phone);
        actSpec.setText(doctor.specialization, false);
        ValidationUtils.setText(tilQualification, doctor.qualification);
        if (doctor.experience > 0) ValidationUtils.setText(tilExperience, String.valueOf(doctor.experience));
        if (doctor.fee > 0) ValidationUtils.setText(tilFee, String.valueOf((int) doctor.fee));
        ValidationUtils.setText(tilHospital, doctor.hospital);
        ValidationUtils.setText(tilAbout, doctor.about);

        findViewById(R.id.btnSaveDoctorProfile).setOnClickListener(v -> save());
    }

    private void save() {
        boolean ok = ValidationUtils.required(tilName, "Enter your name");
        ok &= ValidationUtils.phone(tilPhone);
        ok &= ValidationUtils.required(tilQualification, "Add your qualification");
        ok &= ValidationUtils.positiveNumber(tilFee, "Enter your consultation fee");
        ok &= ValidationUtils.required(tilHospital, "Where do you practise?");
        String spec = actSpec.getText() == null ? "" : actSpec.getText().toString();
        if (spec.isEmpty()) {
            tilSpec.setError("Pick a specialization");
            ok = false;
        } else {
            tilSpec.setError(null);
        }
        if (!ok) return;

        doctor.name = ValidationUtils.text(tilName);
        doctor.phone = ValidationUtils.text(tilPhone);
        doctor.specialization = spec;
        doctor.qualification = ValidationUtils.text(tilQualification);
        doctor.experience = ValidationUtils.intOf(ValidationUtils.text(tilExperience), 0);
        doctor.fee = ValidationUtils.doubleOf(ValidationUtils.text(tilFee), 0);
        doctor.hospital = ValidationUtils.text(tilHospital);
        doctor.about = ValidationUtils.text(tilAbout);
        db.update(doctor);
        session.setName(doctor.name);

        if (firstTime) {
            UiUtils.openFresh(this, DoctorDashboard.class);
        } else {
            toast("Profile updated");
            finish();
        }
    }
}
