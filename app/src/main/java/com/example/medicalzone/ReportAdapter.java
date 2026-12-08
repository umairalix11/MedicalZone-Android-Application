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

public class ReportAdapter extends RecyclerView.Adapter<ReportAdapter.ViewHolder> {

    private final Context context;
    private Cursor cursor;

    public ReportAdapter(Context context, Cursor cursor) {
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
        View view = LayoutInflater.from(context).inflate(R.layout.item_report, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        if (cursor == null || !cursor.moveToPosition(position)) {
            return;
        }

        int titleIdx = cursor.getColumnIndex(ReportDBHelper.COLUMN_TITLE);
        int dateIdx = cursor.getColumnIndex(ReportDBHelper.COLUMN_DATE);
        int pdfIdx = cursor.getColumnIndex(ReportDBHelper.COLUMN_PDF);

        String title = titleIdx != -1 ? cursor.getString(titleIdx) : "Lab Report";
        String date = dateIdx != -1 ? cursor.getString(dateIdx) : "";
        String pdfName = pdfIdx != -1 ? cursor.getString(pdfIdx) : "sample_report.pdf";

        holder.tvReportTitle.setText(title);
        holder.tvDate.setText("Date: " + date);

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, PdfViewerActivity.class);
            intent.putExtra("PDF_NAME", pdfName);
            intent.putExtra("REPORT_TITLE", title);
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return cursor != null ? cursor.getCount() : 0;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvReportTitle, tvDate;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvReportTitle = itemView.findViewById(R.id.tvReportTitle);
            tvDate = itemView.findViewById(R.id.tvDate);
        }
    }
}
