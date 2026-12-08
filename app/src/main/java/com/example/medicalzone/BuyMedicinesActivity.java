package com.example.medicalzone;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.Button;
import android.widget.SearchView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

public class BuyMedicinesActivity extends AppCompatActivity {

    private MedicineManager medicineManager;
    private ShopMedicineAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_buy_medicines);

        medicineManager = new MedicineManager(this);

        RecyclerView recyclerView = findViewById(R.id.recyclerViewShopMedicines);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        Cursor cursor = medicineManager.getAllMedicines();
        adapter = new ShopMedicineAdapter(this, cursor);
        recyclerView.setAdapter(adapter);

        SearchView searchView = findViewById(R.id.searchViewMedicines);
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                filterMedicines(query);
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                filterMedicines(newText);
                return true;
            }
        });

        Button btnViewCart = findViewById(R.id.btnViewCart);
        btnViewCart.setOnClickListener(v -> startActivity(new Intent(this, CartActivity.class)));
    }

    private void filterMedicines(String query) {
        SQLiteDatabase db = medicineManager.getReadableDatabase();
        Cursor cursor;
        if (query == null || query.trim().isEmpty()) {
            cursor = medicineManager.getAllMedicines();
        } else {
            cursor = db.query(MedicineManager.TABLE_MEDICINES, null,
                    MedicineManager.COLUMN_NAME + " LIKE ?",
                    new String[]{"%" + query.trim() + "%"}, null, null, null);
        }
        adapter.swapCursor(cursor);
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
