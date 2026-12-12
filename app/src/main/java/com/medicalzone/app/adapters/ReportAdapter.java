package com.medicalzone.app.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.medicalzone.app.R;
import com.medicalzone.app.models.Report;
import com.medicalzone.app.utils.DateUtils;

import java.util.ArrayList;
import java.util.List;

/** Patient PDF reports. */
public class ReportAdapter extends RecyclerView.Adapter<ReportAdapter.Holder> {
    public interface OnReport { void onReport(Report report); }

    private final List<Report> items = new ArrayList<>();
    private final OnReport listener;

    public ReportAdapter(OnReport listener) {
        this.listener = listener;
    }

    public void submit(List<Report> list) {
        items.clear();
        items.addAll(list);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_report, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder h, int position) {
        Report r = items.get(position);
        h.title.setText(r.testName);
        h.meta.setText(r.title + " · " + DateUtils.pretty(r.date));
        h.itemView.setOnClickListener(v -> listener.onReport(r));
    }

    @Override
    public int getItemCount() { return items.size(); }

    static class Holder extends RecyclerView.ViewHolder {
        final TextView title, meta;

        Holder(View v) {
            super(v);
            title = v.findViewById(R.id.tvReportTitle);
            meta = v.findViewById(R.id.tvReportMeta);
        }
    }
}
