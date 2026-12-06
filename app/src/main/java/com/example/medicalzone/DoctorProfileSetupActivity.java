package com.example.medicalzone;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class DoctorProfileSetupActivity extends AppCompatActivity {

    private DoctorDBHelper dbHelper;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_doctor_profile_setup);

        dbHelper = new DoctorDBHelper(this);
        sessionManager = new SessionManager(this);

        EditText etName = findViewById(R.id.etName);
        EditText etPhone = findViewById(R.id.etPhone);
        EditText etSpecialization = findViewById(R.id.etSpecialization);
        EditText etLicense = findViewById(R.id.etLicense);
        Button btnSaveProfile = findViewById(R.id.btnSaveProfile);

        btnSaveProfile.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String phone = etPhone.getText().toString().trim();
            String specialization = etSpecialization.getText().toString().trim();
            String license = etLicense.getText().toString().trim();

            if (name.isEmpty() || phone.isEmpty() || specialization.isEmpty() || license.isEmpty()) {
                Toast.makeText(this, "Please fill in all profile fields", Toast.LENGTH_SHORT).show();
                return;
            }

            long userId = sessionManager.getUserId();
            boolean success = dbHelper.updateProfile(userId, name, phone, specialization, license);
            if (success) {
                Toast.makeText(this, "Profile setup complete", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(this, DoctorDashboardActivity.class));
                finish();
            } else {
                Toast.makeText(this, "Failed to update profile", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (dbHelper != null) {
            dbHelper.close();
        }
    }
}
