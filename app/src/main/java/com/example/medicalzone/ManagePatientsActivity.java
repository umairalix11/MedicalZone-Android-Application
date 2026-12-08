package com.example.medicalzone;

import android.database.Cursor;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

public class ManagePatientsActivity extends AppCompatActivity {

    private PatientDBHelper patientDBHelper;
    private PatientAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_patients);

        patientDBHelper = new PatientDBHelper(this);

        RecyclerView recyclerView = findViewById(R.id.recyclerViewPatients);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        Cursor cursor = patientDBHelper.getAllPatients();
        adapter = new PatientAdapter(this, cursor, patientDBHelper);
        recyclerView.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (adapter != null && patientDBHelper != null) {
            adapter.swapCursor(patientDBHelper.getAllPatients());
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
