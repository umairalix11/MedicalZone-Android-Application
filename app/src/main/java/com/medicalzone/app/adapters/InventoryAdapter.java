package com.medicalzone.app.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.medicalzone.app.R;
import com.medicalzone.app.models.Medicine;
import com.medicalzone.app.utils.UiUtils;

import java.util.ArrayList;
import java.util.List;

/** Admin stock list with a level bar that turns amber / red as stock runs low. */
public class InventoryAdapter extends RecyclerView.Adapter<InventoryAdapter.Holder> {
    /** Stock at which the bar is full. */
    private static final int FULL_STOCK = 150;

    public interface OnMedicine { void onMedicine(Medicine m); }

    private final List<Medicine> items = new ArrayList<>();
    private final OnMedicine listener;

    public InventoryAdapter(OnMedicine listener) {
        this.listener = listener;
    }

    public void submit(List<Medicine> list) {
        items.clear();
        items.addAll(list);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_inventory, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder h, int position) {
        Medicine m = items.get(position);
        h.name.setText(m.name);
        h.meta.setText(m.category + " · " + m.dosage);
        h.stock.setText(String.valueOf(m.stock));
        h.price.setText(UiUtils.money(m.price));
        UiUtils.bindCategoryIcon(h.iconWrap, h.icon, m.category);

        int color = m.isOutOfStock() ? R.color.tint_red : m.isLowStock() ? R.color.tint_amber : R.color.tint_green;
        int c = ContextCompat.getColor(h.itemView.getContext(), color);
        h.stock.setTextColor(m.isOutOfStock() || m.isLowStock() ? c : ContextCompat.getColor(h.itemView.getContext(), R.color.mz_text));
        h.bar.setIndicatorColor(c);
        int pct = Math.max(m.stock > 0 ? 3 : 0, Math.min(100, m.stock * 100 / FULL_STOCK));
        h.bar.setProgressCompat(pct, true);
        h.itemView.setOnClickListener(v -> listener.onMedicine(m));
    }

    @Override
    public int getItemCount() { return items.size(); }

    static class Holder extends RecyclerView.ViewHolder {
        final TextView name, meta, stock, price;
        final ImageView icon;
        final View iconWrap;
        final LinearProgressIndicator bar;

        Holder(View v) {
            super(v);
            name = v.findViewById(R.id.tvInvName);
            meta = v.findViewById(R.id.tvInvMeta);
            stock = v.findViewById(R.id.tvInvStock);
            price = v.findViewById(R.id.tvInvPrice);
            icon = v.findViewById(R.id.invIcon);
            iconWrap = v.findViewById(R.id.invIconWrap);
            bar = v.findViewById(R.id.invStockBar);
        }
    }
}
