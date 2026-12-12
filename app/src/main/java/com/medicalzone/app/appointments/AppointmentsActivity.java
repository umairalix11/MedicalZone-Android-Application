package com.medicalzone.app.appointments;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.tabs.TabLayout;
import com.medicalzone.app.BaseActivity;
import com.medicalzone.app.R;
import com.medicalzone.app.adapters.AppointmentAdapter;
import com.medicalzone.app.database.AlertsManager;
import com.medicalzone.app.database.PatientDBHelper;
import com.medicalzone.app.models.Appointment;
import com.medicalzone.app.utils.DateUtils;
import com.medicalzone.app.utils.SessionManager;
import com.medicalzone.app.utils.UiUtils;

import java.util.List;

/** Patient appointment history split into Upcoming and Past. */
public class AppointmentsActivity extends BaseActivity {
    private PatientDBHelper db;
    private AppointmentAdapter adapter;
    private RecyclerView recycler;
    private boolean upcoming = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tabs_list);
        setupToolbar("My appointments");
        db = new PatientDBHelper(this);

        recycler = findViewById(R.id.recycler);
        recycler.setLayoutManager(new LinearLayoutManager(this));
        adapter = new AppointmentAdapter(AppointmentAdapter.MODE_PATIENT, new AppointmentAdapter.Actions() {
            @Override public void onPrimary(Appointment a) { }
            @Override public void onSecondary(Appointment a) { cancel(a); }
        });
        recycler.setAdapter(adapter);

        TabLayout tabs = findViewById(R.id.tabs);
        tabs.addTab(tabs.newTab().setText("Upcoming"));
        tabs.addTab(tabs.newTab().setText("Past"));
        tabs.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override public void onTabSelected(TabLayout.Tab tab) {
                upcoming = tab.getPosition() == 0;
                refresh();
            }
            @Override public void onTabUnselected(TabLayout.Tab tab) { }
            @Override public void onTabReselected(TabLayout.Tab tab) { }
        });

        ExtendedFloatingActionButton fab = findViewById(R.id.fabAdd);
        fab.setText("Book visit");
        fab.setVisibility(View.VISIBLE);
        fab.setOnClickListener(v -> startActivity(new Intent(this, AppointmentBookingActivity.class)));
        recycler.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override public void onScrolled(RecyclerView rv, int dx, int dy) {
                if (dy > 8) fab.shrink(); else if (dy < -8) fab.extend();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        refresh();
    }

    private void refresh() {
        List<Appointment> list = db.getAppointments(userId(), upcoming);
        adapter.submit(list);
        UiUtils.setupEmpty(findViewById(R.id.emptyState), R.drawable.ic_calendar,
                upcoming ? "No upcoming visits" : "No past visits",
                upcoming ? "Book a specialist and your visit will appear here." : "Completed and cancelled visits show up here.");
        UiUtils.toggleEmpty(findViewById(R.id.emptyState), recycler, list.isEmpty());
    }

    private void cancel(Appointment a) {
        UiUtils.confirm(this, "Cancel this visit?",
                a.doctorName + " on " + DateUtils.pretty(a.date) + " at " + DateUtils.time12(a.time),
                "Cancel visit", () -> {
                    db.cancelAppointment(a.id);
                    new AlertsManager(this).add(SessionManager.ROLE_DOCTOR, a.doctorId, "Appointment cancelled",
                            "A patient cancelled " + DateUtils.pretty(a.date) + " at " + DateUtils.time12(a.time) + ".");
                    snack("Visit cancelled");
                    refresh();
                });
    }
}
