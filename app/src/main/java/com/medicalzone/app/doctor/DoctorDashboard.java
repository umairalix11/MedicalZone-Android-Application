package com.medicalzone.app.doctor;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.tabs.TabLayout;
import com.medicalzone.app.BaseActivity;
import com.medicalzone.app.R;
import com.medicalzone.app.adapters.AppointmentAdapter;
import com.medicalzone.app.auth.LoginRegisterActivity;
import com.medicalzone.app.database.AlertsManager;
import com.medicalzone.app.database.DoctorDBHelper;
import com.medicalzone.app.models.Appointment;
import com.medicalzone.app.models.Doctor;
import com.medicalzone.app.utils.DateUtils;
import com.medicalzone.app.utils.SessionManager;
import com.medicalzone.app.utils.UiUtils;
import com.medicalzone.app.utils.ProfilePhotos;

import java.util.List;

/** Clinical dashboard: daily stats and the appointment queue with accept / complete actions. */
public class DoctorDashboard extends BaseActivity {
    private static final String[] TAB_STATUS = {Appointment.PENDING, Appointment.CONFIRMED, Appointment.COMPLETED};

    private DoctorDBHelper db;
    private AlertsManager alerts;
    private AppointmentAdapter adapter;
    private RecyclerView recycler;
    private int tab;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_doctor_dashboard);
        UiUtils.statusBar(this, R.color.mz_primary_mid, false);
        db = new DoctorDBHelper(this);
        alerts = new AlertsManager(this);

        findViewById(R.id.docAvatarButton).setOnClickListener(v -> startActivity(new Intent(this, DoctorProfileSetup.class)));
        findViewById(R.id.statPatients).setOnClickListener(v -> startActivity(new Intent(this, PatientsActivity.class)));
        findViewById(R.id.btnDocNotifications).setOnClickListener(v ->
                startActivity(new Intent(this, com.medicalzone.app.patient.NotificationsActivity.class)));
        findViewById(R.id.btnDocLogout).setOnClickListener(v ->
                UiUtils.confirm(this, "Sign out?", "You can sign back in with your email and password.", "Sign out", () -> {
                    session.logout();
                    UiUtils.openFresh(this, LoginRegisterActivity.class);
                }));

        recycler = findViewById(R.id.recycler);
        recycler.setLayoutManager(new LinearLayoutManager(this));
        adapter = new AppointmentAdapter(AppointmentAdapter.MODE_DOCTOR, new AppointmentAdapter.Actions() {
            @Override public void onPrimary(Appointment a) {
                if (Appointment.PENDING.equals(a.status)) {
                    update(a, Appointment.CONFIRMED, "Appointment confirmed",
                            a.doctorName + " confirmed your visit on " + when(a) + ".");
                } else {
                    update(a, Appointment.COMPLETED, "Visit completed",
                            "Thanks for visiting " + a.doctorName + ". Wishing you good health.");
                }
            }
            @Override public void onSecondary(Appointment a) {
                UiUtils.confirm(DoctorDashboard.this, "Decline this visit?",
                        a.patientName + " · " + when(a), "Decline", () ->
                                update(a, Appointment.CANCELLED, "Appointment declined",
                                        a.doctorName + " can't see you on " + when(a) + ". Please pick another slot."));
            }
        });
        recycler.setAdapter(adapter);

        TabLayout tabs = findViewById(R.id.tabs);
        tabs.addTab(tabs.newTab().setText("Requests"));
        tabs.addTab(tabs.newTab().setText("Upcoming"));
        tabs.addTab(tabs.newTab().setText("Done"));
        tabs.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override public void onTabSelected(TabLayout.Tab t) {
                tab = t.getPosition();
                refreshList();
            }
            @Override public void onTabUnselected(TabLayout.Tab t) { }
            @Override public void onTabReselected(TabLayout.Tab t) { }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        Doctor d = db.getById(userId());
        if (d == null) {
            session.logout();
            UiUtils.openFresh(this, LoginRegisterActivity.class);
            return;
        }
        ((TextView) findViewById(R.id.tvDocGreeting)).setText(DateUtils.greeting() + ",");
        ((TextView) findViewById(R.id.tvDocName)).setText(d.displayName());
        ((TextView) findViewById(R.id.tvDocSpec)).setText(d.specialization + " · " + d.hospital);
        ProfilePhotos.bind(findViewById(R.id.tvDocAvatar), ProfilePhotos.Role.DOCTOR, d.id, d.name);
        findViewById(R.id.bannerVerify).setVisibility(d.verified ? View.GONE : View.VISIBLE);
        refreshStats();
        refreshList();
    }

    private void refreshStats() {
        long id = userId();
        ((TextView) findViewById(R.id.tvStatToday)).setText(String.valueOf(db.countToday(id)));
        ((TextView) findViewById(R.id.tvStatPending)).setText(String.valueOf(db.countAppointments(id, Appointment.PENDING)));
        ((TextView) findViewById(R.id.tvStatDone)).setText(String.valueOf(db.countAppointments(id, Appointment.COMPLETED)));
        ((TextView) findViewById(R.id.tvStatPatients)).setText(String.valueOf(db.getPatients(id).size()));
    }

    private void refreshList() {
        List<Appointment> list = db.getAppointments(userId(), TAB_STATUS[tab]);
        adapter.submit(list);
        String[] titles = {"No new requests", "Nothing scheduled", "No completed visits yet"};
        String[] subs = {"New bookings from patients will appear here.",
                "Accepted appointments show up here in time order.",
                "Visits you mark as completed are kept here."};
        UiUtils.setupEmpty(findViewById(R.id.emptyState), R.drawable.ic_calendar, titles[tab], subs[tab]);
        UiUtils.toggleEmpty(findViewById(R.id.emptyState), recycler, list.isEmpty());
    }

    private void update(Appointment a, String status, String title, String message) {
        db.updateAppointmentStatus(a.id, status);
        alerts.add(SessionManager.ROLE_PATIENT, a.patientId, title, message);
        snack(UiUtils.statusLabel(status) + " · " + a.patientName);
        refreshStats();
        refreshList();
    }

    private static String when(Appointment a) {
        return DateUtils.pretty(a.date) + " at " + DateUtils.time12(a.time);
    }
}
