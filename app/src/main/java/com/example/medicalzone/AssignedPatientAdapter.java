package com.example.medicalzone;

import android.content.Context;
import android.database.Cursor;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

public class AssignedPatientAdapter extends RecyclerView.Adapter<AssignedPatientAdapter.ViewHolder> {

    private final Context context;
    private Cursor cursor;

    public AssignedPatientAdapter(Context context, Cursor cursor) {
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
        View view = LayoutInflater.from(context).inflate(android.R.layout.simple_list_item_2, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        if (cursor == null || !cursor.moveToPosition(position)) {
            return;
        }

        int nameIdx = cursor.getColumnIndex(PatientDBHelper.COLUMN_NAME);
        int emailIdx = cursor.getColumnIndex(PatientDBHelper.COLUMN_EMAIL);
        int phoneIdx = cursor.getColumnIndex(PatientDBHelper.COLUMN_PHONE);
        int ageIdx = cursor.getColumnIndex(PatientDBHelper.COLUMN_AGE);
        int genderIdx = cursor.getColumnIndex(PatientDBHelper.COLUMN_GENDER);

        String name = nameIdx != -1 ? cursor.getString(nameIdx) : "";
        String email = emailIdx != -1 ? cursor.getString(emailIdx) : "";
        String phone = phoneIdx != -1 ? cursor.getString(phoneIdx) : "";
        String age = ageIdx != -1 ? cursor.getString(ageIdx) : "";
        String gender = genderIdx != -1 ? cursor.getString(genderIdx) : "";

        String displayName = (name != null && !name.isEmpty()) ? name : email;
        holder.text1.setText(displayName);
        holder.text2.setText("Email: " + email + " | Phone: " + phone + " | Age/Gender: " + age + "/" + gender);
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
