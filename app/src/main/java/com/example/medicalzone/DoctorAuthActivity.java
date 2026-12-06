package com.example.medicalzone;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class DoctorAuthActivity extends AppCompatActivity {

    private boolean isLoginMode = true;
    private DoctorDBHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_doctor_auth);

        dbHelper = new DoctorDBHelper(this);

        TextView tvTitle = findViewById(R.id.tvTitle);
        RadioGroup rgAuthMode = findViewById(R.id.rgAuthMode);
        EditText etEmail = findViewById(R.id.etEmail);
        EditText etPassword = findViewById(R.id.etPassword);
        EditText etSpecialization = findViewById(R.id.etSpecialization);
        EditText etLicense = findViewById(R.id.etLicense);
        Button btnSubmit = findViewById(R.id.btnSubmit);

        rgAuthMode.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.rbLogin) {
                isLoginMode = true;
                tvTitle.setText("Doctor Login");
                btnSubmit.setText("Login");
                etSpecialization.setVisibility(View.GONE);
                etLicense.setVisibility(View.GONE);
            } else {
                isLoginMode = false;
                tvTitle.setText("Doctor Register");
                btnSubmit.setText("Register");
                etSpecialization.setVisibility(View.VISIBLE);
                etLicense.setVisibility(View.VISIBLE);
            }
        });

        btnSubmit.setOnClickListener(v -> {
            String email = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString().trim();
            String specialization = etSpecialization.getText().toString().trim();
            String license = etLicense.getText().toString().trim();

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please fill in all required fields", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!isLoginMode && (specialization.isEmpty() || license.isEmpty())) {
                Toast.makeText(this, "Please fill in specialization and license number", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                Toast.makeText(this, "Invalid email format", Toast.LENGTH_SHORT).show();
                return;
            }

            if (password.length() < 6) {
                Toast.makeText(this, "Password must be at least 6 characters", Toast.LENGTH_SHORT).show();
                return;
            }

            if (isLoginMode) {
                Cursor cursor = dbHelper.checkDoctor(email, password);
                if (cursor != null && cursor.moveToFirst()) {
                    int idIdx = cursor.getColumnIndex(DoctorDBHelper.COLUMN_ID);
                    long userId = idIdx != -1 ? cursor.getLong(idIdx) : -1;
                    int setupIdx = cursor.getColumnIndex(DoctorDBHelper.COLUMN_PROFILE_SETUP);
                    boolean profileSetup = setupIdx != -1 && cursor.getInt(setupIdx) == 1;
                    cursor.close();

                    SessionManager sessionManager = new SessionManager(this);
                    sessionManager.createLoginSession("DOCTOR", userId, email);
                    Toast.makeText(this, "Login successful", Toast.LENGTH_SHORT).show();

                    if (profileSetup) {
                        startActivity(new Intent(this, DoctorDashboardActivity.class));
                    } else {
                        startActivity(new Intent(this, DoctorProfileSetupActivity.class));
                    }
                    finish();
                } else {
                    Toast.makeText(this, "Invalid email or password", Toast.LENGTH_SHORT).show();
                    if (cursor != null) cursor.close();
                }
            } else {
                long id = dbHelper.registerDoctor(email, password, specialization, license);
                if (id != -1) {
                    SessionManager sessionManager = new SessionManager(this);
                    sessionManager.createLoginSession("DOCTOR", id, email);
                    Toast.makeText(this, "Registration successful", Toast.LENGTH_SHORT).show();
                    startActivity(new Intent(this, DoctorProfileSetupActivity.class));
                    finish();
                } else {
                    Toast.makeText(this, "Email already exists or registration failed", Toast.LENGTH_SHORT).show();
                }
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
