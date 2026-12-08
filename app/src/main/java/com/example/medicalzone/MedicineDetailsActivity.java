package com.example.medicalzone;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class MedicineDetailsActivity extends AppCompatActivity {

    private MedicineManager medicineManager;
    private CartDBHelper cartDBHelper;
    private SessionManager sessionManager;
    private long medicineId = -1;
    private int quantity = 1;

    private TextView tvQuantity;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_medicine_details);

        medicineManager = new MedicineManager(this);
        cartDBHelper = new CartDBHelper(this);
        sessionManager = new SessionManager(this);

        medicineId = getIntent().getLongExtra("MEDICINE_ID", -1);

        TextView tvName = findViewById(R.id.tvName);
        TextView tvPrice = findViewById(R.id.tvPrice);
        TextView tvDosage = findViewById(R.id.tvDosage);
        TextView tvStock = findViewById(R.id.tvStock);
        TextView tvDescription = findViewById(R.id.tvDescription);
        tvQuantity = findViewById(R.id.tvQuantity);
        Button btnMinus = findViewById(R.id.btnMinus);
        Button btnPlus = findViewById(R.id.btnPlus);
        Button btnAddToCart = findViewById(R.id.btnAddToCart);

        if (medicineId != -1) {
            Cursor cursor = medicineManager.getMedicineById(medicineId);
            if (cursor != null && cursor.moveToFirst()) {
                int nameIdx = cursor.getColumnIndex(MedicineManager.COLUMN_NAME);
                int priceIdx = cursor.getColumnIndex(MedicineManager.COLUMN_PRICE);
                int dosageIdx = cursor.getColumnIndex(MedicineManager.COLUMN_DOSAGE);
                int stockIdx = cursor.getColumnIndex(MedicineManager.COLUMN_STOCK);
                int descIdx = cursor.getColumnIndex(MedicineManager.COLUMN_DESC);

                String name = nameIdx != -1 ? cursor.getString(nameIdx) : "";
                double price = priceIdx != -1 ? cursor.getDouble(priceIdx) : 0.0;
                String dosage = dosageIdx != -1 ? cursor.getString(dosageIdx) : "";
                int stock = stockIdx != -1 ? cursor.getInt(stockIdx) : 0;
                String desc = descIdx != -1 ? cursor.getString(descIdx) : "";

                tvName.setText(name);
                tvPrice.setText(String.format("$%.2f", price));
                tvDosage.setText("Dosage: " + dosage);
                tvStock.setText("Available Stock: " + stock);
                tvDescription.setText(desc);

                cursor.close();
            }
        }

        btnMinus.setOnClickListener(v -> {
            if (quantity > 1) {
                quantity--;
                tvQuantity.setText(String.valueOf(quantity));
            }
        });

        btnPlus.setOnClickListener(v -> {
            quantity++;
            tvQuantity.setText(String.valueOf(quantity));
        });

        btnAddToCart.setOnClickListener(v -> {
            long userId = sessionManager.getUserId();
            boolean success = cartDBHelper.addToCart(userId, medicineId, quantity);
            if (success) {
                Toast.makeText(this, "Added to cart successfully", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Failed to add to cart", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (medicineManager != null) medicineManager.close();
        if (cartDBHelper != null) cartDBHelper.close();
    }
}
