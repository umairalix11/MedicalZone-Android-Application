package com.medicalzone.app.adapters;

import com.medicalzone.app.utils.ProfilePhotos;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.medicalzone.app.R;
import com.medicalzone.app.models.Doctor;
import com.medicalzone.app.utils.UiUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Doctor directory card with rating, experience, fee and a Book button. */
public class DoctorAdapter extends RecyclerView.Adapter<DoctorAdapter.Holder> {
    public interface OnBook { void onBook(Doctor doctor); }

    private final List<Doctor> items = new ArrayList<>();
    private final OnBook listener;

    public DoctorAdapter(OnBook listener) {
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
        return new Holder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_doctor, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder h, int position) {
        Doctor d = items.get(position);
        ProfilePhotos.bind(h.avatar, ProfilePhotos.Role.DOCTOR, d.id, d.name);
        h.name.setText(d.displayName());
        h.spec.setText(d.specialization);
        h.hospital.setText(d.qualification + (d.hospital.isEmpty() ? "" : " · " + d.hospital));
        h.rating.setText(String.format(Locale.US, "%.1f", d.rating));
        h.exp.setText(d.experience + " yrs exp");
        h.fee.setText(UiUtils.money(d.fee));
        h.verified.setVisibility(d.verified ? View.VISIBLE : View.GONE);
        h.book.setOnClickListener(v -> listener.onBook(d));
        h.itemView.setOnClickListener(v -> listener.onBook(d));
    }

    @Override
    public int getItemCount() { return items.size(); }

    static class Holder extends RecyclerView.ViewHolder {
        final TextView avatar, name, spec, hospital, rating, exp, fee;
        final ImageView verified;
        final MaterialButton book;

        Holder(View v) {
            super(v);
            avatar = v.findViewById(R.id.tvDoctorAvatar);
            name = v.findViewById(R.id.tvDoctorName);
            spec = v.findViewById(R.id.tvDoctorSpec);
            hospital = v.findViewById(R.id.tvDoctorHospital);
            rating = v.findViewById(R.id.tvDoctorRating);
            exp = v.findViewById(R.id.tvDoctorExp);
            fee = v.findViewById(R.id.tvDoctorFee);
            verified = v.findViewById(R.id.ivVerified);
            book = v.findViewById(R.id.btnBook);
        }
    }
}
