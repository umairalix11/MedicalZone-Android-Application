package com.example.medicalzone;

import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

public class ManagePatientsActivity extends AppCompatActivity {

    private PatientDBHelper patientDBHelper;
    private PatientAdapter adapter;
    private TextView tvEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_patients);

        patientDBHelper = new PatientDBHelper(this);

        RecyclerView recyclerView = findViewById(R.id.recyclerViewPatients);
        tvEmpty = findViewById(R.id.tvEmpty);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        Cursor cursor = patientDBHelper.getAllPatients();
        adapter = new PatientAdapter(this, cursor, patientDBHelper);
        recyclerView.setAdapter(adapter);
        updateEmptyState();
    }

    private void updateEmptyState() {
        if (adapter != null && tvEmpty != null) {
            if (adapter.getItemCount() == 0) {
                tvEmpty.setVisibility(View.VISIBLE);
            } else {
                tvEmpty.setVisibility(View.GONE);
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (adapter != null && patientDBHelper != null) {
            adapter.swapCursor(patientDBHelper.getAllPatients());
            updateEmptyState();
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
