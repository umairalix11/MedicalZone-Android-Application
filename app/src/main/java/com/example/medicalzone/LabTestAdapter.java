package com.example.medicalzone;

import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

public class LabTestAdapter extends RecyclerView.Adapter<LabTestAdapter.ViewHolder> {

    private final Context context;
    private Cursor cursor;

    public LabTestAdapter(Context context, Cursor cursor) {
        this.context = context;
        this.cursor = cursor;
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
        View view = LayoutInflater.from(context).inflate(R.layout.item_lab_test, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        if (cursor == null || !cursor.moveToPosition(position)) {
            return;
        }

        int idIdx = cursor.getColumnIndex(LabTestManager.COLUMN_ID);
        int nameIdx = cursor.getColumnIndex(LabTestManager.COLUMN_NAME);
        int priceIdx = cursor.getColumnIndex(LabTestManager.COLUMN_PRICE);
        int prepIdx = cursor.getColumnIndex(LabTestManager.COLUMN_PREP);

        long id = idIdx != -1 ? cursor.getLong(idIdx) : -1;
        String name = nameIdx != -1 ? cursor.getString(nameIdx) : "";
        double price = priceIdx != -1 ? cursor.getDouble(priceIdx) : 0.0;
        String prep = prepIdx != -1 ? cursor.getString(prepIdx) : "";

        holder.tvTestName.setText(name);
        holder.tvPrice.setText(String.format("$%.2f", price));
        holder.tvPreparation.setText("Preparation: " + prep);

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, LabTestDetailsActivity.class);
            intent.putExtra("TEST_ID", id);
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return cursor != null ? cursor.getCount() : 0;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTestName, tvPrice, tvPreparation;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTestName = itemView.findViewById(R.id.tvTestName);
            tvPrice = itemView.findViewById(R.id.tvPrice);
            tvPreparation = itemView.findViewById(R.id.tvPreparation);
        }
    }
}
