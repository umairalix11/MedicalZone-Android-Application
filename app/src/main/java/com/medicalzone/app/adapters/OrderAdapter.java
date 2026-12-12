package com.medicalzone.app.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.medicalzone.app.R;
import com.medicalzone.app.models.Order;
import com.medicalzone.app.utils.DateUtils;
import com.medicalzone.app.utils.UiUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Pharmacy order history. */
public class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.Holder> {
    private final List<Order> items = new ArrayList<>();

    public void submit(List<Order> list) {
        items.clear();
        items.addAll(list);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_order, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder h, int position) {
        Order o = items.get(position);
        h.id.setText(String.format(Locale.US, "Order #MZ%04d", o.id));
        h.date.setText(DateUtils.stampPretty(o.createdAt));
        h.items.setText(o.summary);
        h.count.setText(o.itemCount == 1 ? "1 item" : o.itemCount + " items");
        h.total.setText(UiUtils.money(o.total));
        UiUtils.bindStatus(h.status, o.status);
    }

    @Override
    public int getItemCount() { return items.size(); }

    static class Holder extends RecyclerView.ViewHolder {
        final TextView id, date, items, count, total, status;

        Holder(View v) {
            super(v);
            id = v.findViewById(R.id.tvOrderId);
            date = v.findViewById(R.id.tvOrderDate);
            items = v.findViewById(R.id.tvOrderItems);
            count = v.findViewById(R.id.tvOrderCount);
            total = v.findViewById(R.id.tvOrderTotal);
            status = v.findViewById(R.id.tvOrderStatus);
        }
    }
}
