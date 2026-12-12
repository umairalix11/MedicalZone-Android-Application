package com.medicalzone.app.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;
import com.medicalzone.app.R;
import com.medicalzone.app.models.AppNotification;
import com.medicalzone.app.utils.DateUtils;
import com.medicalzone.app.utils.UiUtils;

import java.util.ArrayList;
import java.util.List;

/** Alert feed; unread items get a tinted card. */
public class NotificationAdapter extends RecyclerView.Adapter<NotificationAdapter.Holder> {
    private final List<AppNotification> items = new ArrayList<>();

    public void submit(List<AppNotification> list) {
        items.clear();
        items.addAll(list);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_notification, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder h, int position) {
        AppNotification n = items.get(position);
        h.title.setText(n.title);
        h.message.setText(n.message);
        h.time.setText(DateUtils.relative(n.createdAt));
        h.card.setCardBackgroundColor(ContextCompat.getColor(h.itemView.getContext(),
                n.read ? R.color.white : R.color.mz_primary_soft));
        h.card.setStrokeColor(ContextCompat.getColor(h.itemView.getContext(),
                n.read ? R.color.mz_divider : R.color.mz_primary_light));
        UiUtils.tintBackground(h.iconWrap, n.read ? R.color.mz_bg : R.color.mz_primary_light);
    }

    @Override
    public int getItemCount() { return items.size(); }

    static class Holder extends RecyclerView.ViewHolder {
        final TextView title, message, time;
        final MaterialCardView card;
        final View iconWrap;

        Holder(View v) {
            super(v);
            card = v.findViewById(R.id.notifCard);
            title = v.findViewById(R.id.tvNotifTitle);
            message = v.findViewById(R.id.tvNotifMessage);
            time = v.findViewById(R.id.tvNotifTime);
            iconWrap = v.findViewById(R.id.notifIconWrap);
        }
    }
}
