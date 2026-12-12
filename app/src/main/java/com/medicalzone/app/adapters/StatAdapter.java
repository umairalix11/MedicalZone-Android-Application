package com.medicalzone.app.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.medicalzone.app.R;
import com.medicalzone.app.models.StatItem;
import com.medicalzone.app.utils.UiUtils;

import java.util.ArrayList;
import java.util.List;

/** Horizontal summary cards on the admin dashboard. */
public class StatAdapter extends RecyclerView.Adapter<StatAdapter.Holder> {
    private final List<StatItem> items = new ArrayList<>();

    public void submit(List<StatItem> list) {
        items.clear();
        items.addAll(list);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_stat_card, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder h, int position) {
        StatItem s = items.get(position);
        h.value.setText(s.value);
        h.label.setText(s.label);
        h.hint.setText(s.hint);
        h.icon.setImageResource(s.iconRes);
        UiUtils.tintIcon(h.icon, s.tintColor);
        UiUtils.tintBackground(h.iconWrap, s.bgColor);
    }

    @Override
    public int getItemCount() { return items.size(); }

    static class Holder extends RecyclerView.ViewHolder {
        final TextView value, label, hint;
        final ImageView icon;
        final View iconWrap;

        Holder(View v) {
            super(v);
            value = v.findViewById(R.id.tvStatValue);
            label = v.findViewById(R.id.tvStatLabel);
            hint = v.findViewById(R.id.tvStatHint);
            icon = v.findViewById(R.id.statIcon);
            iconWrap = v.findViewById(R.id.statIconWrap);
        }
    }
}
