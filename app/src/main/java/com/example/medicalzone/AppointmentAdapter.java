package com.example.medicalzone;

import android.content.Context;
import android.database.Cursor;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

public class AppointmentAdapter extends RecyclerView.Adapter<AppointmentAdapter.ViewHolder> {

    private final Context context;
    private Cursor cursor;
    private final DoctorDBHelper doctorDBHelper;

    public AppointmentAdapter(Context context, Cursor cursor, DoctorDBHelper doctorDBHelper) {
        this.context = context;
        this.cursor = cursor;
        this.doctorDBHelper = doctorDBHelper;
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
        View view = LayoutInflater.from(context).inflate(R.layout.item_appointment, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        if (cursor == null || !cursor.moveToPosition(position)) {
            return;
        }

        int docIdIdx = cursor.getColumnIndex(PatientDBHelper.COLUMN_APP_DOCTOR_ID);
        int dateIdx = cursor.getColumnIndex(PatientDBHelper.COLUMN_APP_DATE);
        int timeIdx = cursor.getColumnIndex(PatientDBHelper.COLUMN_APP_TIME);
        int statusIdx = cursor.getColumnIndex(PatientDBHelper.COLUMN_APP_STATUS);

        long doctorId = docIdIdx != -1 ? cursor.getLong(docIdIdx) : -1;
        String date = dateIdx != -1 ? cursor.getString(dateIdx) : "";
        String time = timeIdx != -1 ? cursor.getString(timeIdx) : "";
        String status = statusIdx != -1 ? cursor.getString(statusIdx) : "PENDING";

        String doctorName = "Doctor #" + doctorId;
        Cursor docCursor = doctorDBHelper.getDoctorById(doctorId);
        if (docCursor != null && docCursor.moveToFirst()) {
            int nameIdx = docCursor.getColumnIndex(DoctorDBHelper.COLUMN_NAME);
            int specIdx = docCursor.getColumnIndex(DoctorDBHelper.COLUMN_SPECIALIZATION);
            String name = nameIdx != -1 ? docCursor.getString(nameIdx) : "";
            String spec = specIdx != -1 ? docCursor.getString(specIdx) : "";
            if (name != null && !name.isEmpty()) {
                doctorName = name + " (" + (spec != null ? spec : "General") + ")";
            }
            docCursor.close();
        }

        holder.tvDoctorInfo.setText(doctorName);
        holder.tvDateTime.setText("Date: " + date + " | Time: " + time);
        holder.tvStatus.setText("Status: " + status);

        if ("CONFIRMED".equalsIgnoreCase(status)) {
            holder.tvStatus.setTextColor(context.getResources().getColor(android.R.color.holo_green_dark));
        } else if ("CANCELLED".equalsIgnoreCase(status)) {
            holder.tvStatus.setTextColor(context.getResources().getColor(android.R.color.holo_red_dark));
        } else {
            holder.tvStatus.setTextColor(context.getResources().getColor(android.R.color.holo_orange_dark));
        }
    }

    @Override
    public int getItemCount() {
        return cursor != null ? cursor.getCount() : 0;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvDoctorInfo, tvDateTime, tvStatus;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDoctorInfo = itemView.findViewById(R.id.tvDoctorInfo);
            tvDateTime = itemView.findViewById(R.id.tvDateTime);
            tvStatus = itemView.findViewById(R.id.tvStatus);
        }
    }
}
