package com.medicalzone.app.adapters;

import com.medicalzone.app.utils.ProfilePhotos;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.medicalzone.app.R;
import com.medicalzone.app.models.Appointment;
import com.medicalzone.app.utils.DateUtils;
import com.medicalzone.app.utils.UiUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * Appointment card used by both portals.
 * Patient mode shows the doctor and a Cancel action; doctor mode shows the
 * patient with Accept / Decline / Complete actions.
 */
public class AppointmentAdapter extends RecyclerView.Adapter<AppointmentAdapter.Holder> {
    public static final int MODE_PATIENT = 0;
    public static final int MODE_DOCTOR = 1;

    public interface Actions {
        void onPrimary(Appointment a);
        void onSecondary(Appointment a);
    }

    private final List<Appointment> items = new ArrayList<>();
    private final int mode;
    private final Actions actions;

    public AppointmentAdapter(int mode, Actions actions) {
        this.mode = mode;
        this.actions = actions;
    }

    public void submit(List<Appointment> list) {
        items.clear();
        items.addAll(list);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_appointment, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder h, int position) {
        Appointment a = items.get(position);
        h.day.setText(DateUtils.dayName(a.date));
        h.dayNum.setText(DateUtils.dayNumber(a.date));
        h.month.setText(DateUtils.monthShort(a.date));
        h.time.setText(DateUtils.time12(a.time));
        UiUtils.bindStatus(h.status, a.status);

        if (mode == MODE_PATIENT) {
            h.itemView.findViewById(R.id.apptAvatarWrap).setVisibility(View.GONE);
            h.name.setText(a.doctorName);
            h.sub.setText(a.specialization + " · " + UiUtils.money(a.fee));
        } else {
            h.itemView.findViewById(R.id.apptAvatarWrap).setVisibility(View.VISIBLE);
            ProfilePhotos.bind(h.itemView.findViewById(R.id.tvApptAvatar), ProfilePhotos.Role.PATIENT, a.patientId, a.patientName);
            h.name.setText(a.patientName);
            StringBuilder sb = new StringBuilder();
            if (a.patientAge > 0) sb.append(a.patientAge).append(" yrs");
            if (!a.patientGender.isEmpty()) sb.append(sb.length() > 0 ? " · " : "").append(a.patientGender);
            if (!a.patientPhone.isEmpty()) sb.append(sb.length() > 0 ? " · " : "").append(a.patientPhone);
            h.sub.setText(sb.toString());
        }

        boolean hasReason = a.reason != null && !a.reason.isEmpty();
        h.reason.setVisibility(hasReason ? View.VISIBLE : View.GONE);
        if (hasReason) h.reason.setText("“" + a.reason + "”");

        boolean showActions = false;
        h.primary.setVisibility(View.GONE);
        h.secondary.setVisibility(View.GONE);
        if (mode == MODE_PATIENT) {
            if (a.isActive()) {
                showActions = true;
                h.secondary.setVisibility(View.VISIBLE);
                h.secondary.setText("Cancel visit");
            }
        } else if (Appointment.PENDING.equals(a.status)) {
            showActions = true;
            h.secondary.setVisibility(View.VISIBLE);
            h.secondary.setText("Decline");
            h.primary.setVisibility(View.VISIBLE);
            h.primary.setText("Accept");
        } else if (Appointment.CONFIRMED.equals(a.status)) {
            showActions = true;
            h.secondary.setVisibility(View.VISIBLE);
            h.secondary.setText("Cancel");
            h.primary.setVisibility(View.VISIBLE);
            h.primary.setText("Mark completed");
        }
        h.actions.setVisibility(showActions ? View.VISIBLE : View.GONE);
        h.primary.setOnClickListener(v -> actions.onPrimary(a));
        h.secondary.setOnClickListener(v -> actions.onSecondary(a));
    }

    @Override
    public int getItemCount() { return items.size(); }

    static class Holder extends RecyclerView.ViewHolder {
        final TextView day, dayNum, month, name, sub, time, status, reason;
        final View actions;
        final MaterialButton primary, secondary;

        Holder(View v) {
            super(v);
            day = v.findViewById(R.id.tvApptDay);
            dayNum = v.findViewById(R.id.tvApptDayNum);
            month = v.findViewById(R.id.tvApptMonth);
            name = v.findViewById(R.id.tvApptName);
            sub = v.findViewById(R.id.tvApptSub);
            time = v.findViewById(R.id.tvApptTime);
            status = v.findViewById(R.id.tvApptStatus);
            reason = v.findViewById(R.id.tvApptReason);
            actions = v.findViewById(R.id.apptActions);
            primary = v.findViewById(R.id.btnApptPrimary);
            secondary = v.findViewById(R.id.btnApptSecondary);
        }
    }
}
