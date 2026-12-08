package com.example.medicalzone;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

public class ManageInventoryActivity extends AppCompatActivity {

    private MedicineManager medicineManager;
    private MedicineAdapter adapter;
    private TextView tvEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_inventory);

        medicineManager = new MedicineManager(this);

        RecyclerView recyclerView = findViewById(R.id.recyclerViewMedicines);
        tvEmpty = findViewById(R.id.tvEmpty);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        Cursor cursor = medicineManager.getAllMedicines();
        adapter = new MedicineAdapter(this, cursor, medicineManager);
        recyclerView.setAdapter(adapter);

        updateEmptyState();

        FloatingActionButton fabAdd = findViewById(R.id.fabAddMedicine);
        fabAdd.setOnClickListener(v -> startActivity(new Intent(this, AddInventoryActivity.class)));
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
        if (adapter != null && medicineManager != null) {
            adapter.swapCursor(medicineManager.getAllMedicines());
            updateEmptyState();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (medicineManager != null) {
            medicineManager.close();
        }
    }
}
