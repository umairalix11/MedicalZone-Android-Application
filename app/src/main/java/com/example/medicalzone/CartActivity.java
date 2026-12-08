package com.example.medicalzone;

import android.content.ContentValues;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class CartActivity extends AppCompatActivity {

    private CartDBHelper cartDBHelper;
    private MedicineManager medicineManager;
    private PatientDBHelper patientDBHelper;
    private NotificationsDBHelper notificationsDBHelper;
    private SessionManager sessionManager;
    private CartAdapter adapter;

    private TextView tvTotalPrice;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);

        cartDBHelper = new CartDBHelper(this);
        medicineManager = new MedicineManager(this);
        patientDBHelper = new PatientDBHelper(this);
        notificationsDBHelper = new NotificationsDBHelper(this);
        sessionManager = new SessionManager(this);

        RecyclerView recyclerView = findViewById(R.id.recyclerViewCart);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        tvTotalPrice = findViewById(R.id.tvTotalPrice);
        Button btnCheckout = findViewById(R.id.btnCheckout);

        long userId = sessionManager.getUserId();
        Cursor cursor = cartDBHelper.getCartItemsForUser(userId);
        adapter = new CartAdapter(this, cursor, cartDBHelper, medicineManager, this::loadCartData);
        recyclerView.setAdapter(adapter);

        btnCheckout.setOnClickListener(v -> performCheckout());
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadCartData();
    }

    private void loadCartData() {
        long userId = sessionManager.getUserId();
        Cursor cursor = cartDBHelper.getCartItemsForUser(userId);
        if (adapter != null) {
            adapter.swapCursor(cursor);
        }

        // Calculate total price
        double total = 0.0;
        if (cursor != null) {
            cursor.moveToPosition(-1);
            while (cursor.moveToNext()) {
                int medIdIdx = cursor.getColumnIndex(CartDBHelper.COLUMN_MEDICINE_ID);
                int qtyIdx = cursor.getColumnIndex(CartDBHelper.COLUMN_QUANTITY);
                long medId = medIdIdx != -1 ? cursor.getLong(medIdIdx) : -1;
                int qty = qtyIdx != -1 ? cursor.getInt(qtyIdx) : 0;

                Cursor medCursor = medicineManager.getMedicineById(medId);
                if (medCursor != null && medCursor.moveToFirst()) {
                    int priceIdx = medCursor.getColumnIndex(MedicineManager.COLUMN_PRICE);
                    double price = priceIdx != -1 ? medCursor.getDouble(priceIdx) : 0.0;
                    total += price * qty;
                    medCursor.close();
                }
            }
        }
        tvTotalPrice.setText(String.format(Locale.getDefault(), "Total: $%.2f", total));
    }

    private void performCheckout() {
        long userId = sessionManager.getUserId();
        SQLiteDatabase db = patientDBHelper.getWritableDatabase();

        db.beginTransaction();
        try {
            Cursor cursor = cartDBHelper.getCartItemsForUser(userId);
            if (cursor == null || cursor.getCount() == 0) {
                Toast.makeText(this, "Your cart is empty", Toast.LENGTH_SHORT).show();
                if (cursor != null) cursor.close();
                db.endTransaction();
                return;
            }

            double totalPrice = 0.0;
            StringBuilder summaryBuilder = new StringBuilder();

            while (cursor.moveToNext()) {
                int medIdIdx = cursor.getColumnIndex(CartDBHelper.COLUMN_MEDICINE_ID);
                int qtyIdx = cursor.getColumnIndex(CartDBHelper.COLUMN_QUANTITY);
                long medId = medIdIdx != -1 ? cursor.getLong(medIdIdx) : -1;
                int qty = qtyIdx != -1 ? cursor.getInt(qtyIdx) : 0;

                // Verify stock
                Cursor medCursor = medicineManager.getMedicineById(medId);
                if (medCursor != null && medCursor.moveToFirst()) {
                    int nameIdx = medCursor.getColumnIndex(MedicineManager.COLUMN_NAME);
                    int stockIdx = medCursor.getColumnIndex(MedicineManager.COLUMN_STOCK);
                    int priceIdx = medCursor.getColumnIndex(MedicineManager.COLUMN_PRICE);

                    String medName = nameIdx != -1 ? medCursor.getString(nameIdx) : "Medicine";
                    int stock = stockIdx != -1 ? medCursor.getInt(stockIdx) : 0;
                    double price = priceIdx != -1 ? medCursor.getDouble(priceIdx) : 0.0;
                    medCursor.close();

                    if (stock < qty) {
                        Toast.makeText(this, "Insufficient stock for " + medName, Toast.LENGTH_LONG).show();
                        cursor.close();
                        db.endTransaction();
                        return;
                    }

                    totalPrice += price * qty;
                    summaryBuilder.append(medName).append(" (x").append(qty).append("), ");

                    // Decrease inventory stock
                    int newStock = stock - qty;
                    ContentValues stockValues = new ContentValues();
                    stockValues.put(MedicineManager.COLUMN_STOCK, newStock);
                    SQLiteDatabase medDb = medicineManager.getWritableDatabase();
                    medDb.update(MedicineManager.TABLE_MEDICINES, stockValues, MedicineManager.COLUMN_ID + "=?", new String[]{String.valueOf(medId)});
                }
            }
            cursor.close();

            String itemsSummary = summaryBuilder.toString();
            if (itemsSummary.endsWith(", ")) {
                itemsSummary = itemsSummary.substring(0, itemsSummary.length() - 2);
            }
            String currentDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

            // Create order in patientDBHelper orders table
            long orderId = patientDBHelper.addOrder(userId, itemsSummary, totalPrice, "CONFIRMED", currentDate);

            if (orderId == -1) {
                throw new RuntimeException("Failed to create order");
            }

            // Clear cart
            cartDBHelper.clearCart(userId);

            db.setTransactionSuccessful();

            // Insert notification
            notificationsDBHelper.addNotification(userId, "Order Placed Successfully", "Your pharmacy order #" + orderId + " has been placed. Total: $" + String.format(Locale.getDefault(), "%.2f", totalPrice));

            Toast.makeText(this, "Order placed successfully!", Toast.LENGTH_SHORT).show();

            Intent intent = new Intent(this, OrderConfirmationActivity.class);
            intent.putExtra("ORDER_ID", orderId);
            intent.putExtra("ORDER_TOTAL", totalPrice);
            intent.putExtra("ORDER_ITEMS", itemsSummary);
            startActivity(intent);
            finish();

        } catch (Exception e) {
            Toast.makeText(this, "Checkout failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        } finally {
            db.endTransaction();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (cartDBHelper != null) cartDBHelper.close();
        if (medicineManager != null) medicineManager.close();
        if (patientDBHelper != null) patientDBHelper.close();
        if (notificationsDBHelper != null) notificationsDBHelper.close();
    }
}
