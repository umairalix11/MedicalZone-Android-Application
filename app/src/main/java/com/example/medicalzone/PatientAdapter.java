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

public class PatientAdapter extends RecyclerView.Adapter<PatientAdapter.PatientViewHolder> {

    private final Context context;
    private Cursor cursor;
    private final PatientDBHelper patientDBHelper;

    public PatientAdapter(Context context, Cursor cursor, PatientDBHelper patientDBHelper) {
        this.context = context;
        this.cursor = cursor;
        this.patientDBHelper = patientDBHelper;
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
    public PatientViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_patient, parent, false);
        return new PatientViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PatientViewHolder holder, int position) {
        if (cursor == null || !cursor.moveToPosition(position)) {
            return;
        }

        int idIdx = cursor.getColumnIndex(PatientDBHelper.COLUMN_ID);
        int nameIdx = cursor.getColumnIndex(PatientDBHelper.COLUMN_NAME);
        int emailIdx = cursor.getColumnIndex(PatientDBHelper.COLUMN_EMAIL);
        int phoneIdx = cursor.getColumnIndex(PatientDBHelper.COLUMN_PHONE);

        long id = idIdx != -1 ? cursor.getLong(idIdx) : -1;
        String name = nameIdx != -1 ? cursor.getString(nameIdx) : "Not Set";
        String email = emailIdx != -1 ? cursor.getString(emailIdx) : "";
        String phone = phoneIdx != -1 ? cursor.getString(phoneIdx) : "N/A";

        holder.tvName.setText(name != null && !name.isEmpty() ? name : email);
        holder.tvEmail.setText("Email: " + email);
        holder.tvPhone.setText("Phone: " + phone);

        holder.btnDelete.setOnClickListener(v -> {
            boolean success = patientDBHelper.deletePatient(id);
            if (success) {
                Toast.makeText(context, "Patient Deleted", Toast.LENGTH_SHORT).show();
                swapCursor(patientDBHelper.getAllPatients());
            } else {
                Toast.makeText(context, "Failed to delete patient", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public int getItemCount() {
        return cursor != null ? cursor.getCount() : 0;
    }

    public static class PatientViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvEmail, tvPhone;
        Button btnDelete;

        public PatientViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvName);
            tvEmail = itemView.findViewById(R.id.tvEmail);
            tvPhone = itemView.findViewById(R.id.tvPhone);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
