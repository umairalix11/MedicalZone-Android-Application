package com.example.medicalzone;

import android.content.Context;
import android.database.Cursor;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

public class BookingDoctorAdapter extends RecyclerView.Adapter<BookingDoctorAdapter.ViewHolder> {

    private final Context context;
    private Cursor cursor;
    private long selectedDoctorId = -1;
    private final OnDoctorSelectedListener listener;

    public interface OnDoctorSelectedListener {
        void onDoctorSelected(long doctorId, String doctorName);
    }

    public BookingDoctorAdapter(Context context, Cursor cursor, OnDoctorSelectedListener listener) {
        this.context = context;
        this.cursor = cursor;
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
        View view = LayoutInflater.from(context).inflate(android.R.layout.simple_list_item_2, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        if (cursor == null || !cursor.moveToPosition(position)) {
            return;
        }

        int idIdx = cursor.getColumnIndex(DoctorDBHelper.COLUMN_ID);
        int nameIdx = cursor.getColumnIndex(DoctorDBHelper.COLUMN_NAME);
        int emailIdx = cursor.getColumnIndex(DoctorDBHelper.COLUMN_EMAIL);
        int specIdx = cursor.getColumnIndex(DoctorDBHelper.COLUMN_SPECIALIZATION);

        long id = idIdx != -1 ? cursor.getLong(idIdx) : -1;
        String name = nameIdx != -1 ? cursor.getString(nameIdx) : "";
        String email = emailIdx != -1 ? cursor.getString(emailIdx) : "";
        String spec = specIdx != -1 ? cursor.getString(specIdx) : "";

        String displayName = (name != null && !name.isEmpty()) ? name : email;
        holder.text1.setText(displayName + " (" + (spec != null ? spec : "General") + ")");
        holder.text2.setText("Email: " + email);

        if (id == selectedDoctorId) {
            holder.itemView.setBackgroundColor(Color.parseColor("#E0F7FA"));
        } else {
            holder.itemView.setBackgroundColor(Color.TRANSPARENT);
        }

        holder.itemView.setOnClickListener(v -> {
            selectedDoctorId = id;
            notifyDataSetChanged();
            if (listener != null) {
                listener.onDoctorSelected(id, displayName);
            }
        });
    }

    @Override
    public int getItemCount() {
        return cursor != null ? cursor.getCount() : 0;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView text1, text2;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            text1 = itemView.findViewById(android.R.id.text1);
            text2 = itemView.findViewById(android.R.id.text2);
        }
    }
}
