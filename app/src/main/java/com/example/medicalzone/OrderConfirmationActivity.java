package com.example.medicalzone;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class OrderConfirmationActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_confirmation);

        long orderId = getIntent().getLongExtra("ORDER_ID", -1);
        double orderTotal = getIntent().getDoubleExtra("ORDER_TOTAL", 0.0);
        String orderItems = getIntent().getStringExtra("ORDER_ITEMS");

        TextView tvSummary = findViewById(R.id.tvOrderSummary);
        Button btnBackHome = findViewById(R.id.btnBackHome);

        tvSummary.setText(String.format(Locale.getDefault(),
                "Order ID: #%d\nItems: %s\nTotal: $%.2f\n\nStatus: CONFIRMED\nYour order has been successfully placed and inventory updated.",
                orderId, orderItems, orderTotal));

        btnBackHome.setOnClickListener(v -> {
            Intent intent = new Intent(this, PatientHomeActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });
    }
}
