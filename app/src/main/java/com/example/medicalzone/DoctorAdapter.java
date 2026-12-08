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

public class DoctorAdapter extends RecyclerView.Adapter<DoctorAdapter.DoctorViewHolder> {

    private final Context context;
    private Cursor cursor;
    private final DoctorDBHelper doctorDBHelper;

    public DoctorAdapter(Context context, Cursor cursor, DoctorDBHelper doctorDBHelper) {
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
    public DoctorViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_doctor, parent, false);
        return new DoctorViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DoctorViewHolder holder, int position) {
        if (cursor == null || !cursor.moveToPosition(position)) {
            return;
        }

        int idIdx = cursor.getColumnIndex(DoctorDBHelper.COLUMN_ID);
        int nameIdx = cursor.getColumnIndex(DoctorDBHelper.COLUMN_NAME);
        int emailIdx = cursor.getColumnIndex(DoctorDBHelper.COLUMN_EMAIL);
        int specIdx = cursor.getColumnIndex(DoctorDBHelper.COLUMN_SPECIALIZATION);
        int statusIdx = cursor.getColumnIndex(DoctorDBHelper.COLUMN_VERIFICATION_STATUS);

        long id = idIdx != -1 ? cursor.getLong(idIdx) : -1;
        String name = nameIdx != -1 ? cursor.getString(nameIdx) : "Not Set";
        String email = emailIdx != -1 ? cursor.getString(emailIdx) : "";
        String spec = specIdx != -1 ? cursor.getString(specIdx) : "";
        int status = statusIdx != -1 ? cursor.getInt(statusIdx) : 0;

        holder.tvName.setText(name != null && !name.isEmpty() ? name : email);
        holder.tvEmail.setText("Email: " + email);
        holder.tvSpecialization.setText("Specialization: " + (spec != null ? spec : "N/A"));

        String statusStr;
        if (status == 1) {
            statusStr = "Status: Approved";
            holder.tvStatus.setTextColor(context.getResources().getColor(android.R.color.holo_green_dark));
        } else if (status == 2) {
            statusStr = "Status: Rejected";
            holder.tvStatus.setTextColor(context.getResources().getColor(android.R.color.holo_red_dark));
        } else {
            statusStr = "Status: Pending";
            holder.tvStatus.setTextColor(context.getResources().getColor(android.R.color.holo_orange_dark));
        }
        holder.tvStatus.setText(statusStr);

        holder.btnApprove.setOnClickListener(v -> {
            boolean success = doctorDBHelper.updateVerificationStatus(id, 1);
            if (success) {
                Toast.makeText(context, "Doctor Approved", Toast.LENGTH_SHORT).show();
                swapCursor(doctorDBHelper.getAllDoctors());
            }
        });

        holder.btnReject.setOnClickListener(v -> {
            boolean success = doctorDBHelper.updateVerificationStatus(id, 2);
            if (success) {
                Toast.makeText(context, "Doctor Rejected", Toast.LENGTH_SHORT).show();
                swapCursor(doctorDBHelper.getAllDoctors());
            }
        });

        holder.btnDelete.setOnClickListener(v -> {
            boolean success = doctorDBHelper.deleteDoctor(id);
            if (success) {
                Toast.makeText(context, "Doctor Deleted", Toast.LENGTH_SHORT).show();
                swapCursor(doctorDBHelper.getAllDoctors());
            }
        });
    }

    @Override
    public int getItemCount() {
        return cursor != null ? cursor.getCount() : 0;
    }

    public static class DoctorViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvEmail, tvSpecialization, tvStatus;
        Button btnApprove, btnReject, btnDelete;

        public DoctorViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvName);
            tvEmail = itemView.findViewById(R.id.tvEmail);
            tvSpecialization = itemView.findViewById(R.id.tvSpecialization);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            btnApprove = itemView.findViewById(R.id.btnApprove);
            btnReject = itemView.findViewById(R.id.btnReject);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
