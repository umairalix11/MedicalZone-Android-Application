package com.example.medicalzone;

import android.content.Context;
import android.database.Cursor;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

public class DoctorAppointmentAdapter extends RecyclerView.Adapter<DoctorAppointmentAdapter.ViewHolder> {

    private final Context context;
    private Cursor cursor;
    private final PatientDBHelper patientDBHelper;
    private final NotificationsDBHelper notificationsDBHelper;
    private final OnStatusChangedListener listener;

    public interface OnStatusChangedListener {
        void onStatusChanged();
    }

    public DoctorAppointmentAdapter(Context context, Cursor cursor, PatientDBHelper patientDBHelper, NotificationsDBHelper notificationsDBHelper, OnStatusChangedListener listener) {
        this.context = context;
        this.cursor = cursor;
        this.patientDBHelper = patientDBHelper;
        this.notificationsDBHelper = notificationsDBHelper;
        this.listener = listener;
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
        View view = LayoutInflater.from(context).inflate(R.layout.item_doctor_appointment, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        if (cursor == null || !cursor.moveToPosition(position)) {
            return;
        }

        int idIdx = cursor.getColumnIndex(PatientDBHelper.COLUMN_APP_ID);
        int patIdIdx = cursor.getColumnIndex(PatientDBHelper.COLUMN_APP_PATIENT_ID);
        int dateIdx = cursor.getColumnIndex(PatientDBHelper.COLUMN_APP_DATE);
        int timeIdx = cursor.getColumnIndex(PatientDBHelper.COLUMN_APP_TIME);
        int statusIdx = cursor.getColumnIndex(PatientDBHelper.COLUMN_APP_STATUS);

        long appId = idIdx != -1 ? cursor.getLong(idIdx) : -1;
        long patientId = patIdIdx != -1 ? cursor.getLong(patIdIdx) : -1;
        String date = dateIdx != -1 ? cursor.getString(dateIdx) : "";
        String time = timeIdx != -1 ? cursor.getString(timeIdx) : "";
        String status = statusIdx != -1 ? cursor.getString(statusIdx) : "PENDING";

        String patientName = "Patient #" + patientId;
        Cursor patCursor = patientDBHelper.getPatientById(patientId);
        if (patCursor != null && patCursor.moveToFirst()) {
            int nameIdx = patCursor.getColumnIndex(PatientDBHelper.COLUMN_NAME);
            int emailIdx = patCursor.getColumnIndex(PatientDBHelper.COLUMN_EMAIL);
            String name = nameIdx != -1 ? patCursor.getString(nameIdx) : "";
            String email = emailIdx != -1 ? patCursor.getString(emailIdx) : "";
            if (name != null && !name.isEmpty()) {
                patientName = name + " (" + email + ")";
            } else if (email != null && !email.isEmpty()) {
                patientName = email;
            }
            patCursor.close();
        }

        holder.tvPatientInfo.setText(patientName);
        holder.tvDateTime.setText("Date: " + date + " | Time: " + time);
        holder.tvStatus.setText("Status: " + status);

        if ("CONFIRMED".equalsIgnoreCase(status)) {
            holder.tvStatus.setTextColor(context.getResources().getColor(android.R.color.holo_green_dark));
        } else if ("CANCELLED".equalsIgnoreCase(status)) {
            holder.tvStatus.setTextColor(context.getResources().getColor(android.R.color.holo_red_dark));
        } else {
            holder.tvStatus.setTextColor(context.getResources().getColor(android.R.color.holo_orange_dark));
        }

        holder.btnAccept.setOnClickListener(v -> {
            boolean updated = patientDBHelper.updateAppointmentStatus(appId, "CONFIRMED");
            if (updated) {
                notificationsDBHelper.addNotification(patientId, "Appointment Confirmed", "Your appointment on " + date + " at " + time + " has been Confirmed.");
                Toast.makeText(context, "Appointment Confirmed", Toast.LENGTH_SHORT).show();
                if (listener != null) listener.onStatusChanged();
            }
        });

        holder.btnReject.setOnClickListener(v -> {
            boolean updated = patientDBHelper.updateAppointmentStatus(appId, "CANCELLED");
            if (updated) {
                notificationsDBHelper.addNotification(patientId, "Appointment Cancelled", "Your appointment on " + date + " at " + time + " has been Cancelled/Rejected.");
                Toast.makeText(context, "Appointment Rejected", Toast.LENGTH_SHORT).show();
                if (listener != null) listener.onStatusChanged();
            }
        });
    }

    @Override
    public int getItemCount() {
        return cursor != null ? cursor.getCount() : 0;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvPatientInfo, tvDateTime, tvStatus;
        Button btnAccept, btnReject;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvPatientInfo = itemView.findViewById(R.id.tvPatientInfo);
            tvDateTime = itemView.findViewById(R.id.tvDateTime);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            btnAccept = itemView.findViewById(R.id.btnAccept);
            btnReject = itemView.findViewById(R.id.btnReject);
        }
    }
}
