package com.medicalzone.app.auth;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.ColorRes;
import androidx.annotation.DrawableRes;

import com.medicalzone.app.BaseActivity;
import com.medicalzone.app.R;
import com.medicalzone.app.utils.UiUtils;

/** Role picker: routes to the patient, doctor or administrator sign-in. */
public class LoginRegisterActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login_register);
        UiUtils.statusBar(this, R.color.mz_primary_mid, false);

        View patient = findViewById(R.id.cardPatient);
        View doctor = findViewById(R.id.cardDoctor);
        View admin = findViewById(R.id.cardAdmin);

        bindRole(patient, "I'm a patient", "Book visits, order medicines, view reports",
                R.drawable.ic_person, R.color.tint_teal, R.color.tint_teal_bg);
        bindRole(doctor, "I'm a doctor", "Manage your queue and patients",
                R.drawable.ic_medical, R.color.tint_blue, R.color.tint_blue_bg);
        bindRole(admin, "Administrator", "Doctors, patients and pharmacy stock",
                R.drawable.ic_shield, R.color.tint_violet, R.color.tint_violet_bg);

        patient.setOnClickListener(v -> startActivity(new Intent(this, PatientAuthActivity.class)));
        doctor.setOnClickListener(v -> startActivity(new Intent(this, DoctorAuthActivity.class)));
        admin.setOnClickListener(v -> startActivity(new Intent(this, AdminLoginActivity.class)));

        UiUtils.staggerIn(patient, doctor, admin);
    }

    private void bindRole(View card, String title, String subtitle,
                          @DrawableRes int icon, @ColorRes int tint, @ColorRes int bg) {
        ((TextView) card.findViewById(R.id.roleTitle)).setText(title);
        ((TextView) card.findViewById(R.id.roleSubtitle)).setText(subtitle);
        ImageView iv = card.findViewById(R.id.roleIcon);
        iv.setImageResource(icon);
        UiUtils.tintIcon(iv, tint);
        UiUtils.tintBackground(card.findViewById(R.id.roleIconWrap), bg);
    }
}
