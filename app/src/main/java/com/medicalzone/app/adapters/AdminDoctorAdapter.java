package com.medicalzone.app.adapters;

import com.medicalzone.app.utils.ProfilePhotos;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.medicalzone.app.R;
import com.medicalzone.app.models.Doctor;
import com.medicalzone.app.utils.UiUtils;

import java.util.ArrayList;
import java.util.List;

/** Doctor account management: verify / suspend, edit and delete. */
public class AdminDoctorAdapter extends RecyclerView.Adapter<AdminDoctorAdapter.Holder> {
    public interface Listener {
        void onToggleVerify(Doctor d);
        void onEdit(Doctor d);
        void onDelete(Doctor d);
    }

    private final List<Doctor> items = new ArrayList<>();
    private final Listener listener;

    public AdminDoctorAdapter(Listener listener) {
        this.listener = listener;
    }

    public void submit(List<Doctor> list) {
        items.clear();
        items.addAll(list);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_admin_doctor, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder h, int position) {
        Doctor d = items.get(position);
        ProfilePhotos.bind(h.avatar, ProfilePhotos.Role.DOCTOR, d.id, d.name);
        h.name.setText(d.displayName());
        h.meta.setText(d.specialization + " · " + d.experience + " yrs · " + UiUtils.money(d.fee));
        h.email.setText(d.email);
        if (d.verified) {
            h.verify.setText("Suspend");
            h.verify.setIconResource(R.drawable.ic_close);
            h.verify.setBackgroundTintList(ColorStateList.valueOf(
                    ContextCompat.getColor(h.itemView.getContext(), R.color.status_cancelled_bg)));
            h.verify.setTextColor(ContextCompat.getColor(h.itemView.getContext(), R.color.tint_red));
            h.verify.setIconTint(ColorStateList.valueOf(ContextCompat.getColor(h.itemView.getContext(), R.color.tint_red)));
        } else {
            h.verify.setText("Verify");
            h.verify.setIconResource(R.drawable.ic_check);
            h.verify.setBackgroundTintList(ColorStateList.valueOf(
                    ContextCompat.getColor(h.itemView.getContext(), R.color.mz_primary)));
            h.verify.setTextColor(ContextCompat.getColor(h.itemView.getContext(), R.color.white));
            h.verify.setIconTint(ColorStateList.valueOf(ContextCompat.getColor(h.itemView.getContext(), R.color.white)));
        }
        h.verify.setOnClickListener(v -> listener.onToggleVerify(d));
        h.edit.setOnClickListener(v -> listener.onEdit(d));
        h.delete.setOnClickListener(v -> listener.onDelete(d));
        h.itemView.setOnClickListener(v -> listener.onEdit(d));
    }

    @Override
    public int getItemCount() { return items.size(); }

    static class Holder extends RecyclerView.ViewHolder {
        final TextView avatar, name, meta, email;
        final MaterialButton verify, edit, delete;

        Holder(View v) {
            super(v);
            avatar = v.findViewById(R.id.tvAdmDocAvatar);
            name = v.findViewById(R.id.tvAdmDocName);
            meta = v.findViewById(R.id.tvAdmDocMeta);
            email = v.findViewById(R.id.tvAdmDocEmail);
            verify = v.findViewById(R.id.btnAdmDocVerify);
            edit = v.findViewById(R.id.btnAdmDocEdit);
            delete = v.findViewById(R.id.btnAdmDocDelete);
        }
    }
}
