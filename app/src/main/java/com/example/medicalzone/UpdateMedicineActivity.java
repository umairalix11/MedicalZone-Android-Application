package com.example.medicalzone;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class UpdateMedicineActivity extends AppCompatActivity {

    private MedicineManager medicineManager;
    private long medicineId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_update_medicine);

        medicineManager = new MedicineManager(this);
        medicineId = getIntent().getLongExtra("MEDICINE_ID", -1);

        EditText etName = findViewById(R.id.etName);
        EditText etPrice = findViewById(R.id.etPrice);
        EditText etDosage = findViewById(R.id.etDosage);
        EditText etStock = findViewById(R.id.etStock);
        EditText etDescription = findViewById(R.id.etDescription);
        Button btnUpdate = findViewById(R.id.btnUpdate);

        if (medicineId != -1) {
            Cursor cursor = medicineManager.getMedicineById(medicineId);
            if (cursor != null && cursor.moveToFirst()) {
                int nameIdx = cursor.getColumnIndex(MedicineManager.COLUMN_NAME);
                int priceIdx = cursor.getColumnIndex(MedicineManager.COLUMN_PRICE);
                int dosageIdx = cursor.getColumnIndex(MedicineManager.COLUMN_DOSAGE);
                int stockIdx = cursor.getColumnIndex(MedicineManager.COLUMN_STOCK);
                int descIdx = cursor.getColumnIndex(MedicineManager.COLUMN_DESC);

                if (nameIdx != -1) etName.setText(cursor.getString(nameIdx));
                if (priceIdx != -1) etPrice.setText(String.valueOf(cursor.getDouble(priceIdx)));
                if (dosageIdx != -1) etDosage.setText(cursor.getString(dosageIdx));
                if (stockIdx != -1) etStock.setText(String.valueOf(cursor.getInt(stockIdx)));
                if (descIdx != -1) etDescription.setText(cursor.getString(descIdx));

                cursor.close();
            }
        }

        btnUpdate.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String priceStr = etPrice.getText().toString().trim();
            String dosage = etDosage.getText().toString().trim();
            String stockStr = etStock.getText().toString().trim();
            String description = etDescription.getText().toString().trim();

            if (name.isEmpty() || priceStr.isEmpty() || dosage.isEmpty() || stockStr.isEmpty() || description.isEmpty()) {
                Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                double price = Double.parseDouble(priceStr);
                int stock = Integer.parseInt(stockStr);

                boolean success = medicineManager.updateMedicine(medicineId, name, price, dosage, stock, description);
                if (success) {
                    Toast.makeText(this, "Medicine updated successfully", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(this, "Failed to update medicine", Toast.LENGTH_SHORT).show();
                }
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Invalid price or stock format", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (medicineManager != null) {
            medicineManager.close();
        }
    }
}
