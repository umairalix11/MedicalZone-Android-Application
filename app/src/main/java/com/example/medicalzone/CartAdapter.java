package com.example.medicalzone;

import android.content.Context;
import android.database.Cursor;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.ViewHolder> {

    private final Context context;
    private Cursor cursor;
    private final CartDBHelper cartDBHelper;
    private final MedicineManager medicineManager;
    private final OnCartChangedListener listener;

    public interface OnCartChangedListener {
        void onCartChanged();
    }

    public CartAdapter(Context context, Cursor cursor, CartDBHelper cartDBHelper, MedicineManager medicineManager, OnCartChangedListener listener) {
        this.context = context;
        this.cursor = cursor;
        this.cartDBHelper = cartDBHelper;
        this.medicineManager = medicineManager;
        this.listener = listener;
    }

    public void swapCursor(Cursor newCursor) {
        if (cursor != null) {
            cursor.close();
        }
        cursor = newCursor;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_cart, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        if (cursor == null || !cursor.moveToPosition(position)) {
            return;
        }

        int idIdx = cursor.getColumnIndex(CartDBHelper.COLUMN_ID);
        int medIdIdx = cursor.getColumnIndex(CartDBHelper.COLUMN_MEDICINE_ID);
        int qtyIdx = cursor.getColumnIndex(CartDBHelper.COLUMN_QUANTITY);

        long cartId = idIdx != -1 ? cursor.getLong(idIdx) : -1;
        long medicineId = medIdIdx != -1 ? cursor.getLong(medIdIdx) : -1;
        int quantity = qtyIdx != -1 ? cursor.getInt(qtyIdx) : 1;

        String medName = "Medicine #" + medicineId;
        double price = 0.0;
        Cursor medCursor = medicineManager.getMedicineById(medicineId);
        if (medCursor != null && medCursor.moveToFirst()) {
            int nameIdx = medCursor.getColumnIndex(MedicineManager.COLUMN_NAME);
            int priceIdx = medCursor.getColumnIndex(MedicineManager.COLUMN_PRICE);
            medName = nameIdx != -1 ? medCursor.getString(nameIdx) : medName;
            price = priceIdx != -1 ? medCursor.getDouble(priceIdx) : 0.0;
            medCursor.close();
        }

        holder.tvMedicineName.setText(medName);
        holder.tvPrice.setText(String.format("$%.2f each (Subtotal: $%.2f)", price, price * quantity));
        holder.tvQuantity.setText(String.valueOf(quantity));

        holder.btnPlus.setOnClickListener(v -> {
            cartDBHelper.updateQuantity(cartId, quantity + 1);
            if (listener != null) listener.onCartChanged();
        });

        holder.btnMinus.setOnClickListener(v -> {
            if (quantity > 1) {
                cartDBHelper.updateQuantity(cartId, quantity - 1);
                if (listener != null) listener.onCartChanged();
            } else {
                cartDBHelper.removeFromCart(cartId);
                if (listener != null) listener.onCartChanged();
            }
        });

        holder.btnRemove.setOnClickListener(v -> {
            cartDBHelper.removeFromCart(cartId);
            Toast.makeText(context, "Item removed from cart", Toast.LENGTH_SHORT).show();
            if (listener != null) listener.onCartChanged();
        });
    }

    @Override
    public int getItemCount() {
        return cursor != null ? cursor.getCount() : 0;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvMedicineName, tvPrice, tvQuantity;
        Button btnPlus, btnMinus, btnRemove;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvMedicineName = itemView.findViewById(R.id.tvMedicineName);
            tvPrice = itemView.findViewById(R.id.tvPrice);
            tvQuantity = itemView.findViewById(R.id.tvQuantity);
            btnPlus = itemView.findViewById(R.id.btnPlus);
            btnMinus = itemView.findViewById(R.id.btnMinus);
            btnRemove = itemView.findViewById(R.id.btnRemove);
        }
    }
}
