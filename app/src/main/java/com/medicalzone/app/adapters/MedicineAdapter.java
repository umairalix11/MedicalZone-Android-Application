package com.medicalzone.app.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.medicalzone.app.R;
import com.medicalzone.app.models.Medicine;
import com.medicalzone.app.utils.UiUtils;
import com.medicalzone.app.utils.MedicinePhotos;

import java.util.ArrayList;
import java.util.List;

/** Two-column storefront grid. */
public class MedicineAdapter extends RecyclerView.Adapter<MedicineAdapter.Holder> {
    public interface Listener {
        void onOpen(Medicine m);
        void onAdd(Medicine m, View source);
    }

    private final List<Medicine> items = new ArrayList<>();
    private final Listener listener;

    public MedicineAdapter(Listener listener) {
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
        return new Holder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_medicine, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder h, int position) {
        Medicine m = items.get(position);
        h.name.setText(m.name);
        h.dosage.setText(m.dosage);
        h.price.setText(UiUtils.money(m.price));
        h.rx.setVisibility(m.requiresRx ? View.VISIBLE : View.GONE);
        UiUtils.bindCategoryIcon(h.iconWrap, h.icon, m.category);

        MedicinePhotos.bind(h.photo, m, true);

        int color;
        if (m.isOutOfStock()) {
            h.stock.setText("Out of stock");
            color = R.color.tint_red;
        } else if (m.isLowStock()) {
            h.stock.setText("Only " + m.stock + " left");
            color = R.color.tint_amber;
        } else {
            h.stock.setText("In stock");
            color = R.color.tint_green;
        }
        h.stock.setTextColor(ContextCompat.getColor(h.itemView.getContext(), color));
        h.add.setEnabled(!m.isOutOfStock());
        h.itemView.setAlpha(m.isOutOfStock() ? 0.6f : 1f);
        h.add.setOnClickListener(v -> listener.onAdd(m, v));
        h.itemView.setOnClickListener(v -> listener.onOpen(m));
    }

    @Override
    public int getItemCount() { return items.size(); }

    static class Holder extends RecyclerView.ViewHolder {
        final TextView name, dosage, price, stock, rx;
        final ImageView icon, photo;
        final View iconWrap;
        final MaterialButton add;

        Holder(View v) {
            super(v);
            name = v.findViewById(R.id.tvMedName);
            dosage = v.findViewById(R.id.tvMedDosage);
            price = v.findViewById(R.id.tvMedPrice);
            stock = v.findViewById(R.id.tvMedStock);
            rx = v.findViewById(R.id.tvMedRx);
            icon = v.findViewById(R.id.medIcon);
            photo = v.findViewById(R.id.medPhoto);
            iconWrap = v.findViewById(R.id.medIconWrap);
            add = v.findViewById(R.id.btnAddMed);
        }
    }
}
