package com.example.medicalzone;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class LoginRegisterActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login_register);

        Button btnPatient = findViewById(R.id.btnPatient);
        Button btnDoctor = findViewById(R.id.btnDoctor);
        Button btnAdmin = findViewById(R.id.btnAdmin);

        btnPatient.setOnClickListener(v -> startActivity(new Intent(this, PatientAuthActivity.class)));
        btnDoctor.setOnClickListener(v -> startActivity(new Intent(this, DoctorAuthActivity.class)));
        btnAdmin.setOnClickListener(v -> startActivity(new Intent(this, AdminAuthActivity.class)));
    }
}
