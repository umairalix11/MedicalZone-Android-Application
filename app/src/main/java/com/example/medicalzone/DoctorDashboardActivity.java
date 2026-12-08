package com.example.medicalzone;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

public class DoctorDashboardActivity extends AppCompatActivity {

    private PatientDBHelper patientDBHelper;
    private NotificationsDBHelper notificationsDBHelper;
    private SessionManager sessionManager;
    private DoctorAppointmentAdapter adapter;

    private TextView tvPendingCount, tvWelcome;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_doctor_dashboard);

        patientDBHelper = new PatientDBHelper(this);
        notificationsDBHelper = new NotificationsDBHelper(this);
        sessionManager = new SessionManager(this);

        tvWelcome = findViewById(R.id.tvDoctorWelcome);
        tvPendingCount = findViewById(R.id.tvPendingCount);
        tvWelcome.setText("Welcome, Dr. " + sessionManager.getEmail());

        Button btnViewPatients = findViewById(R.id.btnViewPatients);
        Button btnLogout = findViewById(R.id.btnLogout);

        btnViewPatients.setOnClickListener(v -> startActivity(new Intent(this, PatientsActivity.class)));

        btnLogout.setOnClickListener(v -> {
            sessionManager.logout();
            startActivity(new Intent(this, LoginRegisterActivity.class));
            finish();
        });

        RecyclerView recyclerView = findViewById(R.id.recyclerViewDoctorAppointments);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        long doctorId = sessionManager.getUserId();
        Cursor cursor = patientDBHelper.getAppointmentsForDoctor(doctorId);
        adapter = new DoctorAppointmentAdapter(this, cursor, patientDBHelper, notificationsDBHelper, this::loadData);
        recyclerView.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadData();
    }

    private void loadData() {
        long doctorId = sessionManager.getUserId();
        Cursor cursor = patientDBHelper.getAppointmentsForDoctor(doctorId);
        if (adapter != null) {
            adapter.swapCursor(cursor);
        }

        // Count pending appointments
        int pendingCount = 0;
        if (cursor != null) {
            cursor.moveToPosition(-1);
            while (cursor.moveToNext()) {
                int statusIdx = cursor.getColumnIndex(PatientDBHelper.COLUMN_APP_STATUS);
                String status = statusIdx != -1 ? cursor.getString(statusIdx) : "";
                if ("PENDING".equalsIgnoreCase(status)) {
                    pendingCount++;
                }
            }
        }
        tvPendingCount.setText(String.valueOf(pendingCount));
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (patientDBHelper != null) patientDBHelper.close();
        if (notificationsDBHelper != null) notificationsDBHelper.close();
    }
}
