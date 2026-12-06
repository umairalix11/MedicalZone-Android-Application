package com.example.medicalzone;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class PatientAuthActivity extends AppCompatActivity {

    private boolean isLoginMode = true;
    private PatientDBHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_patient_auth);

        dbHelper = new PatientDBHelper(this);

        TextView tvTitle = findViewById(R.id.tvTitle);
        RadioGroup rgAuthMode = findViewById(R.id.rgAuthMode);
        EditText etEmail = findViewById(R.id.etEmail);
        EditText etPassword = findViewById(R.id.etPassword);
        Button btnSubmit = findViewById(R.id.btnSubmit);

        rgAuthMode.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.rbLogin) {
                isLoginMode = true;
                tvTitle.setText("Patient Login");
                btnSubmit.setText("Login");
            } else {
                isLoginMode = false;
                tvTitle.setText("Patient Register");
                btnSubmit.setText("Register");
            }
        });

        btnSubmit.setOnClickListener(v -> {
            String email = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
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
                Cursor cursor = dbHelper.checkPatient(email, password);
                if (cursor != null && cursor.moveToFirst()) {
                    int idIdx = cursor.getColumnIndex(PatientDBHelper.COLUMN_ID);
                    long userId = idIdx != -1 ? cursor.getLong(idIdx) : -1;
                    int setupIdx = cursor.getColumnIndex(PatientDBHelper.COLUMN_PROFILE_SETUP);
                    boolean profileSetup = setupIdx != -1 && cursor.getInt(setupIdx) == 1;
                    cursor.close();

                    SessionManager sessionManager = new SessionManager(this);
                    sessionManager.createLoginSession("PATIENT", userId, email);
                    Toast.makeText(this, "Login successful", Toast.LENGTH_SHORT).show();

                    if (profileSetup) {
                        startActivity(new Intent(this, PatientDashboardActivity.class));
                    } else {
                        startActivity(new Intent(this, PatientProfileSetupActivity.class));
                    }
                    finish();
                } else {
                    Toast.makeText(this, "Invalid email or password", Toast.LENGTH_SHORT).show();
                    if (cursor != null) cursor.close();
                }
            } else {
                long id = dbHelper.registerPatient(email, password);
                if (id != -1) {
                    SessionManager sessionManager = new SessionManager(this);
                    sessionManager.createLoginSession("PATIENT", id, email);
                    Toast.makeText(this, "Registration successful", Toast.LENGTH_SHORT).show();
                    startActivity(new Intent(this, PatientProfileSetupActivity.class));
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
