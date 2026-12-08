package com.example.medicalzone;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

public class ManageInventoryActivity extends AppCompatActivity {

    private MedicineManager medicineManager;
    private MedicineAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_inventory);

        medicineManager = new MedicineManager(this);

        RecyclerView recyclerView = findViewById(R.id.recyclerViewMedicines);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        Cursor cursor = medicineManager.getAllMedicines();
        adapter = new MedicineAdapter(this, cursor, medicineManager);
        recyclerView.setAdapter(adapter);

        FloatingActionButton fabAdd = findViewById(R.id.fabAddMedicine);
        fabAdd.setOnClickListener(v -> startActivity(new Intent(this, AddInventoryActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (adapter != null && medicineManager != null) {
            adapter.swapCursor(medicineManager.getAllMedicines());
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
