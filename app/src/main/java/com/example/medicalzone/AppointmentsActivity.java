package com.example.medicalzone;

import android.database.Cursor;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

public class AppointmentsActivity extends AppCompatActivity {

    private PatientDBHelper patientDBHelper;
    private DoctorDBHelper doctorDBHelper;
    private SessionManager sessionManager;
    private AppointmentAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_appointments);

        patientDBHelper = new PatientDBHelper(this);
        doctorDBHelper = new DoctorDBHelper(this);
        sessionManager = new SessionManager(this);

        RecyclerView recyclerView = findViewById(R.id.recyclerViewAppointments);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        long patientId = sessionManager.getUserId();
        Cursor cursor = patientDBHelper.getAppointmentsForPatient(patientId);
        adapter = new AppointmentAdapter(this, cursor, doctorDBHelper);
        recyclerView.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (adapter != null && patientDBHelper != null) {
            long patientId = sessionManager.getUserId();
            adapter.swapCursor(patientDBHelper.getAppointmentsForPatient(patientId));
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (patientDBHelper != null) patientDBHelper.close();
        if (doctorDBHelper != null) doctorDBHelper.close();
    }
}
