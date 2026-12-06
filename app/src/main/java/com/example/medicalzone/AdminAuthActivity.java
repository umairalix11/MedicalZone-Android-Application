package com.example.medicalzone;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class AdminAuthActivity extends AppCompatActivity {

    private AdminDBHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_auth);

        dbHelper = new AdminDBHelper(this);

        EditText etEmail = findViewById(R.id.etEmail);
        EditText etPassword = findViewById(R.id.etPassword);
        Button btnLogin = findViewById(R.id.btnLogin);

        btnLogin.setOnClickListener(v -> {
            String email = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            Cursor cursor = dbHelper.checkAdmin(email, password);
            if (cursor != null && cursor.moveToFirst()) {
                int idIdx = cursor.getColumnIndex(AdminDBHelper.COLUMN_ID);
                long adminId = idIdx != -1 ? cursor.getLong(idIdx) : 1;
                cursor.close();

                SessionManager sessionManager = new SessionManager(this);
                sessionManager.createLoginSession("ADMIN", adminId, email);
                Toast.makeText(this, "Admin Login successful", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(this, AdminDashboardActivity.class));
                finish();
            } else {
                Toast.makeText(this, "Invalid admin credentials", Toast.LENGTH_SHORT).show();
                if (cursor != null) cursor.close();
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
