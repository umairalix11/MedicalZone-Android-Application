package com.medicalzone.app.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.medicalzone.app.R;
import com.medicalzone.app.models.Report;
import com.medicalzone.app.utils.DateUtils;
import com.medicalzone.app.utils.UiUtils;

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
        boolean scan = r.isScanned();
        h.source.setText(scan ? "Scanned" : "Lab");
        h.source.setTextColor(ContextCompat.getColor(h.itemView.getContext(), scan ? R.color.tint_violet : R.color.tint_teal));
        UiUtils.tintBackground(h.source, scan ? R.color.tint_violet_bg : R.color.tint_teal_bg);
        UiUtils.tintBackground(h.iconWrap, scan ? R.color.tint_violet_bg : R.color.tint_red_bg);
        h.badgeText.setTextColor(ContextCompat.getColor(h.itemView.getContext(), scan ? R.color.tint_violet : R.color.tint_red));
        h.itemView.setOnClickListener(v -> listener.onReport(r));
    }

    @Override
    public int getItemCount() { return items.size(); }

    static class Holder extends RecyclerView.ViewHolder {
        final TextView title, meta, source, badgeText;
        final View iconWrap;

        Holder(View v) {
            super(v);
            source = v.findViewById(R.id.tvReportSource);
            badgeText = v.findViewById(R.id.tvReportBadgeText);
            iconWrap = v.findViewById(R.id.reportIconWrap);
            title = v.findViewById(R.id.tvReportTitle);
            meta = v.findViewById(R.id.tvReportMeta);
        }
    }
}
