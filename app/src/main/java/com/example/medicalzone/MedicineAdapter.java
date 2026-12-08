package com.example.medicalzone;

import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

public class MedicineAdapter extends RecyclerView.Adapter<MedicineAdapter.MedicineViewHolder> {

    private final Context context;
    private Cursor cursor;
    private final MedicineManager medicineManager;

    public MedicineAdapter(Context context, Cursor cursor, MedicineManager medicineManager) {
        this.context = context;
        this.cursor = cursor;
        this.medicineManager = medicineManager;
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
    public MedicineViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_medicine, parent, false);
        return new MedicineViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MedicineViewHolder holder, int position) {
        if (cursor == null || !cursor.moveToPosition(position)) {
            return;
        }

        int idIdx = cursor.getColumnIndex(MedicineManager.COLUMN_ID);
        int nameIdx = cursor.getColumnIndex(MedicineManager.COLUMN_NAME);
        int priceIdx = cursor.getColumnIndex(MedicineManager.COLUMN_PRICE);
        int dosageIdx = cursor.getColumnIndex(MedicineManager.COLUMN_DOSAGE);
        int stockIdx = cursor.getColumnIndex(MedicineManager.COLUMN_STOCK);

        long id = idIdx != -1 ? cursor.getLong(idIdx) : -1;
        String name = nameIdx != -1 ? cursor.getString(nameIdx) : "";
        double price = priceIdx != -1 ? cursor.getDouble(priceIdx) : 0.0;
        String dosage = dosageIdx != -1 ? cursor.getString(dosageIdx) : "";
        int stock = stockIdx != -1 ? cursor.getInt(stockIdx) : 0;

        holder.tvName.setText(name);
        holder.tvPrice.setText(String.format("$%.2f", price));
        holder.tvDosage.setText("Dosage: " + dosage);
        holder.tvStock.setText("Stock: " + stock);

        holder.btnEdit.setOnClickListener(v -> {
            Intent intent = new Intent(context, UpdateMedicineActivity.class);
            intent.putExtra("MEDICINE_ID", id);
            context.startActivity(intent);
        });

        holder.btnDelete.setOnClickListener(v -> {
            boolean success = medicineManager.deleteMedicine(id);
            if (success) {
                Toast.makeText(context, "Medicine deleted", Toast.LENGTH_SHORT).show();
                swapCursor(medicineManager.getAllMedicines());
            } else {
                Toast.makeText(context, "Failed to delete medicine", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public int getItemCount() {
        return cursor != null ? cursor.getCount() : 0;
    }

    public static class MedicineViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvPrice, tvDosage, tvStock;
        Button btnEdit, btnDelete;

        public MedicineViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvName);
            tvPrice = itemView.findViewById(R.id.tvPrice);
            tvDosage = itemView.findViewById(R.id.tvDosage);
            tvStock = itemView.findViewById(R.id.tvStock);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
