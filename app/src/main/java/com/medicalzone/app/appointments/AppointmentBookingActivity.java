package com.medicalzone.app.appointments;

import com.medicalzone.app.utils.ProfilePhotos;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.textfield.TextInputLayout;
import com.medicalzone.app.BaseActivity;
import com.medicalzone.app.R;
import com.medicalzone.app.adapters.DoctorAdapter;
import com.medicalzone.app.database.AlertsManager;
import com.medicalzone.app.database.DoctorDBHelper;
import com.medicalzone.app.database.PatientDBHelper;
import com.medicalzone.app.models.Doctor;
import com.medicalzone.app.models.Patient;
import com.medicalzone.app.utils.Constants;
import com.medicalzone.app.utils.DateUtils;
import com.medicalzone.app.utils.SessionManager;
import com.medicalzone.app.utils.UiUtils;
import com.medicalzone.app.utils.ValidationUtils;

import java.util.List;
import java.util.Set;

/** Specialist directory with filter chips, and a bottom sheet to pick a day and slot. */
public class AppointmentBookingActivity extends BaseActivity {
    private DoctorDBHelper doctors;
    private PatientDBHelper patients;
    private DoctorAdapter adapter;
    private RecyclerView recycler;
    private TextView count;
    private String specialization = "All";
    private String query = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_appointment_booking);
        setupToolbar("Find a doctor");
        doctors = new DoctorDBHelper(this);
        patients = new PatientDBHelper(this);

        String preset = getIntent().getStringExtra(Constants.EXTRA_SPECIALIZATION);
        if (preset != null) specialization = preset;

        count = findViewById(R.id.tvDoctorCount);
        recycler = findViewById(R.id.recycler);
        recycler.setLayoutManager(new LinearLayoutManager(this));
        adapter = new DoctorAdapter(this::showBookingSheet);
        recycler.setAdapter(adapter);
        UiUtils.setupEmpty(findViewById(R.id.emptyState), R.drawable.ic_medical, "No doctors found",
                "Try another specialty or clear your search.");

        ChipGroup group = findViewById(R.id.chipSpecialty);
        addChip(group, "All");
        for (String s : Constants.SPECIALIZATIONS) addChip(group, s);
        group.setOnCheckedStateChangeListener((g, ids) -> {
            if (ids.isEmpty()) return;
            Chip c = g.findViewById(ids.get(0));
            specialization = (String) c.getTag();
            refresh();
        });

        EditText search = findViewById(R.id.tilDoctorSearchInput);
        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void afterTextChanged(Editable s) {
                query = s.toString();
                refresh();
            }
        });
        refresh();
    }

    private void addChip(ChipGroup group, String label) {
        Chip chip = (Chip) LayoutInflater.from(this).inflate(R.layout.item_chip_filter, group, false);
        chip.setId(View.generateViewId());
        chip.setText(label);
        chip.setTag(label);
        group.addView(chip);
        if (label.equals(specialization)) chip.setChecked(true);
    }

    private void refresh() {
        List<Doctor> list = doctors.getDoctors(specialization, query, true);
        adapter.submit(list);
        count.setText(list.size() == 1 ? "1 doctor available" : list.size() + " doctors available");
        UiUtils.toggleEmpty(findViewById(R.id.emptyState), recycler, list.isEmpty());
    }

    /** The signature moment: pick a day, watch free slots appear, confirm in one tap. */
    private void showBookingSheet(Doctor doctor) {
        BottomSheetDialog dialog = new BottomSheetDialog(this);
        View v = LayoutInflater.from(this).inflate(R.layout.bottom_sheet_booking, null, false);
        dialog.setContentView(v);
        dialog.getBehavior().setState(BottomSheetBehavior.STATE_EXPANDED);
        dialog.getBehavior().setSkipCollapsed(true);

        ProfilePhotos.bind(v.findViewById(R.id.tvSheetAvatar), ProfilePhotos.Role.DOCTOR, doctor.id, doctor.name);
        ((TextView) v.findViewById(R.id.tvSheetDoctor)).setText(doctor.displayName());
        ((TextView) v.findViewById(R.id.tvSheetSpec)).setText(doctor.specialization + " · " + doctor.experience + " yrs");
        ((TextView) v.findViewById(R.id.tvSheetFee)).setText(UiUtils.money(doctor.fee));
        ((TextView) v.findViewById(R.id.tvSheetAbout)).setText(doctor.about);

        ChipGroup dates = v.findViewById(R.id.chipDates);
        ChipGroup slots = v.findViewById(R.id.chipSlots);
        TextView summary = v.findViewById(R.id.tvBookingSummary);
        TextView slotsLeft = v.findViewById(R.id.tvSlotsLeft);
        MaterialButton confirm = v.findViewById(R.id.btnConfirmBooking);
        TextInputLayout reason = v.findViewById(R.id.tilReason);

        final String[] selectedDate = new String[1];
        final String[] selectedSlot = new String[1];

        slots.setOnCheckedStateChangeListener((g, ids) -> {
            selectedSlot[0] = ids.isEmpty() ? null : (String) g.findViewById(ids.get(0)).getTag();
            confirm.setEnabled(selectedSlot[0] != null);
            if (selectedSlot[0] == null) {
                summary.setText("Pick a time to continue");
            } else {
                summary.setText(DateUtils.prettyLong(selectedDate[0]) + "\n" + DateUtils.time12(selectedSlot[0])
                        + "  ·  " + UiUtils.money(doctor.fee));
                UiUtils.pop(summary);
            }
        });

        dates.setOnCheckedStateChangeListener((g, ids) -> {
            if (ids.isEmpty()) return;
            selectedDate[0] = (String) g.findViewById(ids.get(0)).getTag();
            selectedSlot[0] = null;
            confirm.setEnabled(false);
            summary.setText("Pick a time to continue");
            int free = fillSlots(slots, doctor.id, selectedDate[0]);
            slotsLeft.setText(free == 0 ? "Fully booked" : free + " free");
        });

        List<String> days = DateUtils.nextDays(7);
        for (int i = 0; i < days.size(); i++) {
            String day = days.get(i);
            Chip chip = (Chip) LayoutInflater.from(this).inflate(R.layout.item_chip_slot, dates, false);
            chip.setId(View.generateViewId());
            chip.setTag(day);
            chip.setText(DateUtils.dayName(day) + "  " + DateUtils.dayNumber(day));
            dates.addView(chip);
            if (i == 0) chip.setChecked(true);
        }

        confirm.setOnClickListener(x -> {
            if (selectedDate[0] == null || selectedSlot[0] == null) return;
            long id = patients.bookAppointment(userId(), doctor.id, selectedDate[0], selectedSlot[0],
                    ValidationUtils.text(reason));
            if (id < 0) {
                toast("That slot was just taken. Pick another time.");
                int free = fillSlots(slots, doctor.id, selectedDate[0]);
                slotsLeft.setText(free + " free");
                return;
            }
            Patient me = patients.getById(userId());
            String when = DateUtils.pretty(selectedDate[0]) + " at " + DateUtils.time12(selectedSlot[0]);
            AlertsManager alerts = new AlertsManager(this);
            alerts.add(SessionManager.ROLE_PATIENT, userId(), "Appointment requested",
                    doctor.displayName() + " · " + when + ". You'll be notified once it's confirmed.");
            alerts.add(SessionManager.ROLE_DOCTOR, doctor.id, "New appointment request",
                    (me == null ? "A patient" : me.name) + " booked " + when + ".");
            dialog.dismiss();
            UiUtils.showSuccess(this, "Visit requested",
                    doctor.displayName() + "\n" + when, () -> startActivity(new Intent(this, AppointmentsActivity.class)));
        });

        dialog.show();
    }

    /** Rebuilds the slot chips; taken or past slots are shown disabled. @return free slot count */
    private int fillSlots(ChipGroup slots, long doctorId, String date) {
        slots.removeAllViews();
        Set<String> booked = doctors.getBookedSlots(doctorId, date);
        boolean today = DateUtils.isToday(date);
        String now = DateUtils.nowTime();
        int free = 0;
        for (String slot : Constants.TIME_SLOTS) {
            Chip chip = (Chip) LayoutInflater.from(this).inflate(R.layout.item_chip_slot, slots, false);
            chip.setId(View.generateViewId());
            chip.setTag(slot);
            chip.setText(DateUtils.time12(slot));
            boolean available = !booked.contains(slot) && !(today && slot.compareTo(now) <= 0);
            chip.setEnabled(available);
            if (available) free++;
            slots.addView(chip);
        }
        UiUtils.staggerIn(childrenOf(slots));
        return free;
    }

    private static View[] childrenOf(ChipGroup g) {
        View[] views = new View[g.getChildCount()];
        for (int i = 0; i < views.length; i++) views[i] = g.getChildAt(i);
        return views;
    }
}
