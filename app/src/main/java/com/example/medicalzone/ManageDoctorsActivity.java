package com.example.medicalzone;

import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

public class ManageDoctorsActivity extends AppCompatActivity {

    private DoctorDBHelper doctorDBHelper;
    private DoctorAdapter adapter;
    private TextView tvEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_doctors);

        doctorDBHelper = new DoctorDBHelper(this);

        RecyclerView recyclerView = findViewById(R.id.recyclerViewDoctors);
        tvEmpty = findViewById(R.id.tvEmpty);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        Cursor cursor = doctorDBHelper.getAllDoctors();
        adapter = new DoctorAdapter(this, cursor, doctorDBHelper);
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
        if (adapter != null && doctorDBHelper != null) {
            adapter.swapCursor(doctorDBHelper.getAllDoctors());
            updateEmptyState();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (doctorDBHelper != null) {
            doctorDBHelper.close();
        }
    }
}
