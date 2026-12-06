package com.example.medicalzone;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            SessionManager sessionManager = new SessionManager(this);
            if (sessionManager.isLoggedIn()) {
                String role = sessionManager.getRole();
                if ("PATIENT".equals(role)) {
                    PatientDBHelper dbHelper = new PatientDBHelper(this);
                    android.database.Cursor cursor = dbHelper.getPatientById(sessionManager.getUserId());
                    boolean profileSetup = false;
                    if (cursor != null && cursor.moveToFirst()) {
                        int idx = cursor.getColumnIndex(PatientDBHelper.COLUMN_PROFILE_SETUP);
                        if (idx != -1) {
                            profileSetup = cursor.getInt(idx) == 1;
                        }
                        cursor.close();
                    }
                    dbHelper.close();

                    if (profileSetup) {
                        startActivity(new Intent(this, PatientDashboardActivity.class));
                    } else {
                        startActivity(new Intent(this, PatientProfileSetupActivity.class));
                    }
                } else if ("DOCTOR".equals(role)) {
                    DoctorDBHelper dbHelper = new DoctorDBHelper(this);
                    android.database.Cursor cursor = dbHelper.getDoctorById(sessionManager.getUserId());
                    boolean profileSetup = false;
                    if (cursor != null && cursor.moveToFirst()) {
                        int idx = cursor.getColumnIndex(DoctorDBHelper.COLUMN_PROFILE_SETUP);
                        if (idx != -1) {
                            profileSetup = cursor.getInt(idx) == 1;
                        }
                        cursor.close();
                    }
                    dbHelper.close();

                    if (profileSetup) {
                        startActivity(new Intent(this, DoctorDashboardActivity.class));
                    } else {
                        startActivity(new Intent(this, DoctorProfileSetupActivity.class));
                    }
                } else if ("ADMIN".equals(role)) {
                    startActivity(new Intent(this, AdminDashboardActivity.class));
                } else {
                    startActivity(new Intent(this, LoginRegisterActivity.class));
                }
            } else {
                startActivity(new Intent(this, LoginRegisterActivity.class));
            }
            finish();
        }, 2000);
    }
}
