package com.example.medicalzone;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

public class PatientHomeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_patient_home);

        SessionManager sessionManager = new SessionManager(this);
        TextView tvWelcome = findViewById(R.id.tvPatientWelcome);
        tvWelcome.setText("Welcome, " + sessionManager.getEmail() + "!");

        CardView cardDoctors = findViewById(R.id.cardDoctors);
        CardView cardPharmacy = findViewById(R.id.cardPharmacy);
        CardView cardLabTests = findViewById(R.id.cardLabTests);
        CardView cardReports = findViewById(R.id.cardReports);
        CardView cardChatbot = findViewById(R.id.cardChatbot);
        CardView cardHealthTips = findViewById(R.id.cardHealthTips);

        cardDoctors.setOnClickListener(v -> startActivity(new Intent(this, AppointmentBookingActivity.class)));
        cardPharmacy.setOnClickListener(v -> Toast.makeText(this, "Pharmacy module coming soon", Toast.LENGTH_SHORT).show());
        cardLabTests.setOnClickListener(v -> Toast.makeText(this, "Lab Tests module coming soon", Toast.LENGTH_SHORT).show());
        cardReports.setOnClickListener(v -> Toast.makeText(this, "Reports module coming soon", Toast.LENGTH_SHORT).show());
        cardChatbot.setOnClickListener(v -> Toast.makeText(this, "AI Chatbot coming soon", Toast.LENGTH_SHORT).show());
        cardHealthTips.setOnClickListener(v -> Toast.makeText(this, "Health Tips coming soon", Toast.LENGTH_SHORT).show());

        Button btnNavHome = findViewById(R.id.btnNavHome);
        Button btnNavAppointments = findViewById(R.id.btnNavAppointments);
        Button btnNavNotifications = findViewById(R.id.btnNavNotifications);
        Button btnNavLogout = findViewById(R.id.btnNavLogout);

        btnNavHome.setOnClickListener(v -> {
            // Already here
        });
        btnNavAppointments.setOnClickListener(v -> startActivity(new Intent(this, AppointmentsActivity.class)));
        btnNavNotifications.setOnClickListener(v -> startActivity(new Intent(this, NotificationsActivity.class)));
        btnNavLogout.setOnClickListener(v -> {
            sessionManager.logout();
            startActivity(new Intent(this, LoginRegisterActivity.class));
            finish();
        });
    }
}
