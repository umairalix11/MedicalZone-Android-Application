package com.example.medicalzone;

import android.database.Cursor;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

public class PatientsActivity extends AppCompatActivity {

    private PatientDBHelper patientDBHelper;
    private SessionManager sessionManager;
    private AssignedPatientAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_doctor_patients);

        patientDBHelper = new PatientDBHelper(this);
        sessionManager = new SessionManager(this);

        RecyclerView recyclerView = findViewById(R.id.recyclerViewAssignedPatients);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        long doctorId = sessionManager.getUserId();
        Cursor cursor = patientDBHelper.getAssignedPatientsForDoctor(doctorId);
        adapter = new AssignedPatientAdapter(this, cursor);
        recyclerView.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (adapter != null && patientDBHelper != null) {
            long doctorId = sessionManager.getUserId();
            adapter.swapCursor(patientDBHelper.getAssignedPatientsForDoctor(doctorId));
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (patientDBHelper != null) {
            patientDBHelper.close();
        }
    }
}
