package com.medicalzone.app.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.medicalzone.app.R;
import com.medicalzone.app.models.LabTest;
import com.medicalzone.app.utils.UiUtils;

import java.util.ArrayList;
import java.util.List;

/** Laboratory test catalogue rows. */
public class LabTestAdapter extends RecyclerView.Adapter<LabTestAdapter.Holder> {
    public interface OnTest { void onTest(LabTest test); }

    private final List<LabTest> items = new ArrayList<>();
    private final OnTest listener;

    public LabTestAdapter(OnTest listener) {
        this.listener = listener;
    }

    public void submit(List<LabTest> list) {
        items.clear();
        items.addAll(list);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_lab_test, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder h, int position) {
        LabTest t = items.get(position);
        h.name.setText(t.name);
        h.meta.setText(t.category + " · " + t.duration);
        h.price.setText(UiUtils.money(t.price));
        h.fasting.setVisibility(t.fasting ? View.VISIBLE : View.GONE);
        h.itemView.setOnClickListener(v -> listener.onTest(t));
    }

    @Override
    public int getItemCount() { return items.size(); }

    static class Holder extends RecyclerView.ViewHolder {
        final TextView name, meta, price, fasting;

        Holder(View v) {
            super(v);
            name = v.findViewById(R.id.tvLabName);
            meta = v.findViewById(R.id.tvLabMeta);
            price = v.findViewById(R.id.tvLabPrice);
            fasting = v.findViewById(R.id.tvLabFasting);
        }
    }
}
