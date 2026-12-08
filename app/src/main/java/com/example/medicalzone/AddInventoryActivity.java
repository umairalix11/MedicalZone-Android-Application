package com.example.medicalzone;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class AddInventoryActivity extends AppCompatActivity {

    private MedicineManager medicineManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_inventory);

        medicineManager = new MedicineManager(this);

        EditText etName = findViewById(R.id.etName);
        EditText etPrice = findViewById(R.id.etPrice);
        EditText etDosage = findViewById(R.id.etDosage);
        EditText etStock = findViewById(R.id.etStock);
        EditText etDescription = findViewById(R.id.etDescription);
        Button btnSave = findViewById(R.id.btnSave);

        btnSave.setOnClickListener(v -> {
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

                long id = medicineManager.addMedicine(name, price, dosage, stock, description);
                if (id != -1) {
                    Toast.makeText(this, "Medicine added successfully", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(this, "Failed to add medicine", Toast.LENGTH_SHORT).show();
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
