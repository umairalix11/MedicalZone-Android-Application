package com.medicalzone.app.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.medicalzone.app.R;
import com.medicalzone.app.models.HealthTip;
import com.medicalzone.app.utils.UiUtils;

import java.util.ArrayList;
import java.util.List;

/** Wellness articles, as a horizontal carousel (home) or a vertical feed. */
public class HealthTipAdapter extends RecyclerView.Adapter<HealthTipAdapter.Holder> {
    public interface OnTipClick { void onTip(HealthTip tip); }

    private final List<HealthTip> items = new ArrayList<>();
    private final boolean carousel;
    private final OnTipClick listener;

    public HealthTipAdapter(boolean carousel, OnTipClick listener) {
        this.carousel = carousel;
        this.listener = listener;
    }

    public void submit(List<HealthTip> tips) {
        items.clear();
        items.addAll(tips);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        int layout = carousel ? R.layout.item_health_tip_card : R.layout.item_health_tip;
        return new Holder(LayoutInflater.from(parent.getContext()).inflate(layout, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder h, int position) {
        HealthTip t = items.get(position);
        h.category.setText(t.category);
        h.category.setTextColor(ContextCompat.getColor(h.itemView.getContext(), t.tintColor));
        h.title.setText(t.title);
        h.summary.setText(t.summary);
        h.read.setText(t.readMinutes + " min read");
        h.icon.setImageResource(t.iconRes);
        UiUtils.tintIcon(h.icon, t.tintColor);
        if (carousel) {
            h.iconWrap.setBackgroundColor(ContextCompat.getColor(h.itemView.getContext(), t.bgColor));
        } else {
            UiUtils.tintBackground(h.iconWrap, t.bgColor);
        }
        h.itemView.setOnClickListener(v -> listener.onTip(t));
    }

    @Override
    public int getItemCount() { return items.size(); }

    static class Holder extends RecyclerView.ViewHolder {
        final TextView category, title, summary, read;
        final ImageView icon;
        final View iconWrap;

        Holder(View v) {
            super(v);
            category = v.findViewById(R.id.tvTipCategory);
            title = v.findViewById(R.id.tvTipTitle);
            summary = v.findViewById(R.id.tvTipSummary);
            read = v.findViewById(R.id.tvTipRead);
            icon = v.findViewById(R.id.tipIcon);
            iconWrap = v.findViewById(R.id.tipIconWrap);
        }
    }
}
