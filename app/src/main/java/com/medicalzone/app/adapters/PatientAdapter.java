package com.medicalzone.app.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.medicalzone.app.R;
import com.medicalzone.app.models.Patient;
import com.medicalzone.app.utils.UiUtils;

import java.util.ArrayList;
import java.util.List;

/** Patient directory for doctors (read-only) and administrators (with delete). */
public class PatientAdapter extends RecyclerView.Adapter<PatientAdapter.Holder> {
    public interface Listener {
        void onOpen(Patient p);
        void onDelete(Patient p);
    }

    private final List<Patient> items = new ArrayList<>();
    private final boolean adminMode;
    private final Listener listener;

    public PatientAdapter(boolean adminMode, Listener listener) {
        this.adminMode = adminMode;
        this.listener = listener;
    }

    public void submit(List<Patient> list) {
        items.clear();
        items.addAll(list);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_patient, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder h, int position) {
        Patient p = items.get(position);
        UiUtils.bindAvatar(h.avatar, p.name);
        h.name.setText(p.name);
        StringBuilder meta = new StringBuilder();
        if (p.age > 0) meta.append(p.age).append(" yrs");
        if (!p.gender.isEmpty()) meta.append(meta.length() > 0 ? " · " : "").append(p.gender);
        if (!p.bloodGroup.isEmpty()) meta.append(meta.length() > 0 ? " · " : "").append(p.bloodGroup);
        if (meta.length() == 0) meta.append(p.email);
        h.meta.setText(meta.toString());
        h.contact.setText(p.phone.isEmpty() ? "No phone" : p.phone);
        h.visits.setText(p.visits == 1 ? "1 visit" : p.visits + " visits");
        h.delete.setVisibility(adminMode ? View.VISIBLE : View.GONE);
        h.delete.setOnClickListener(v -> listener.onDelete(p));
        h.itemView.setOnClickListener(v -> listener.onOpen(p));
    }

    @Override
    public int getItemCount() { return items.size(); }

    static class Holder extends RecyclerView.ViewHolder {
        final TextView avatar, name, meta, contact, visits;
        final View delete;

        Holder(View v) {
            super(v);
            avatar = v.findViewById(R.id.tvPatientAvatar);
            name = v.findViewById(R.id.tvPatientName);
            meta = v.findViewById(R.id.tvPatientMeta);
            contact = v.findViewById(R.id.tvPatientContact);
            visits = v.findViewById(R.id.tvPatientVisits);
            delete = v.findViewById(R.id.btnPatientDelete);
        }
    }
}
