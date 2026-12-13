package com.medicalzone.app.patient;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.ColorRes;
import androidx.annotation.DrawableRes;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.medicalzone.app.BaseActivity;
import com.medicalzone.app.R;
import com.medicalzone.app.adapters.HealthTipAdapter;
import com.medicalzone.app.appointments.AppointmentBookingActivity;
import com.medicalzone.app.appointments.AppointmentsActivity;
import com.medicalzone.app.chatbot.ChatbotActivity;
import com.medicalzone.app.chatbot.HealthTipsActivity;
import com.medicalzone.app.database.AlertsManager;
import com.medicalzone.app.database.PatientDBHelper;
import com.medicalzone.app.diagnostics.LabTestsActivity;
import com.medicalzone.app.diagnostics.ViewReportActivity;
import com.medicalzone.app.models.Appointment;
import com.medicalzone.app.models.Patient;
import com.medicalzone.app.pharmacy.BuyMedicinesActivity;
import com.medicalzone.app.utils.Constants;
import com.medicalzone.app.utils.DateUtils;
import com.medicalzone.app.utils.HealthTipsRepository;
import com.medicalzone.app.utils.SessionManager;
import com.medicalzone.app.utils.UiUtils;

/** Patient dashboard: greeting, next visit, service grid and wellness carousel. */
public class PatientHomeActivity extends BaseActivity {
    private PatientDBHelper db;
    private AlertsManager alerts;
    private BottomNavigationView bottomNav;
    private boolean animated;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_patient_home);
        UiUtils.statusBar(this, R.color.mz_primary_mid, false);
        db = new PatientDBHelper(this);
        alerts = new AlertsManager(this);

        findViewById(R.id.tvHomeAvatar).setOnClickListener(v -> open(ProfileActivity.class));
        findViewById(R.id.btnNotifications).setOnClickListener(v -> open(NotificationsActivity.class));
        findViewById(R.id.cardSearch).setOnClickListener(v -> {
            Intent i = new Intent(this, BuyMedicinesActivity.class);
            i.putExtra(Constants.EXTRA_QUERY, "");
            startActivity(i);
        });
        findViewById(R.id.btnSeeAppointments).setOnClickListener(v -> open(AppointmentsActivity.class));
        findViewById(R.id.cardUpcoming).setOnClickListener(v -> open(AppointmentsActivity.class));
        findViewById(R.id.btnBookNow).setOnClickListener(v -> open(AppointmentBookingActivity.class));
        findViewById(R.id.btnSeeTips).setOnClickListener(v -> open(HealthTipsActivity.class));

        bindTile(R.id.tileDoctor, "Book Doctor", "10 specialties", R.drawable.ic_medical,
                R.color.tint_teal, R.color.tint_teal_bg, AppointmentBookingActivity.class);
        bindTile(R.id.tileLab, "Lab Tests", "Home sampling", R.drawable.ic_flask,
                R.color.tint_blue, R.color.tint_blue_bg, LabTestsActivity.class);
        bindTile(R.id.tilePharmacy, "Pharmacy", "Cash on delivery", R.drawable.ic_pharmacy,
                R.color.tint_pink, R.color.tint_pink_bg, BuyMedicinesActivity.class);
        bindTile(R.id.tileReports, "My Reports", "View & scan", R.drawable.ic_report,
                R.color.tint_violet, R.color.tint_violet_bg, ViewReportActivity.class);
        bindTile(R.id.tileBot, "Health Bot", "Ask anything", R.drawable.ic_bot,
                R.color.tint_amber, R.color.tint_amber_bg, ChatbotActivity.class);
        bindTile(R.id.tileTips, "Wellness", "Daily tips", R.drawable.ic_bulb,
                R.color.tint_green, R.color.tint_green_bg, HealthTipsActivity.class);

        RecyclerView rv = findViewById(R.id.rvHomeTips);
        rv.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        HealthTipAdapter tips = new HealthTipAdapter(true, tip -> HealthTipsActivity.showTip(this, tip));
        tips.submit(HealthTipsRepository.getAll());
        rv.setAdapter(tips);

        bottomNav = findViewById(R.id.bottomNav);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_appointments) open(AppointmentsActivity.class);
            else if (id == R.id.nav_pharmacy) open(BuyMedicinesActivity.class);
            else if (id == R.id.nav_profile) open(ProfileActivity.class);
            return id == R.id.nav_home;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        bottomNav.getMenu().findItem(R.id.nav_home).setChecked(true);
        Patient p = db.getById(userId());
        if (p == null) {
            session.logout();
            UiUtils.openFresh(this, com.medicalzone.app.auth.LoginRegisterActivity.class);
            return;
        }
        ((TextView) findViewById(R.id.tvGreeting)).setText(DateUtils.greeting() + ",");
        ((TextView) findViewById(R.id.tvHomeName)).setText(p.firstName());
        ((TextView) findViewById(R.id.tvHomeAvatar)).setText(UiUtils.initials(p.name));

        View dot = findViewById(R.id.notifDot);
        boolean unread = alerts.unreadCount(SessionManager.ROLE_PATIENT, p.id) > 0;
        if (unread && dot.getVisibility() != View.VISIBLE) UiUtils.pop(dot);
        dot.setVisibility(unread ? View.VISIBLE : View.GONE);

        bindUpcoming(db.getNextAppointment(p.id));

        if (!animated) {
            animated = true;
            UiUtils.staggerIn(findViewById(R.id.cardSearch), findViewById(R.id.tileDoctor), findViewById(R.id.tileLab),
                    findViewById(R.id.tilePharmacy), findViewById(R.id.tileReports), findViewById(R.id.tileBot),
                    findViewById(R.id.tileTips));
        }
    }

    private void bindUpcoming(Appointment a) {
        View card = findViewById(R.id.cardUpcoming);
        View empty = findViewById(R.id.cardNoUpcoming);
        if (a == null) {
            card.setVisibility(View.GONE);
            empty.setVisibility(View.VISIBLE);
            return;
        }
        card.setVisibility(View.VISIBLE);
        empty.setVisibility(View.GONE);
        ((TextView) findViewById(R.id.tvUpcomingAvatar)).setText(UiUtils.initials(a.doctorName));
        ((TextView) findViewById(R.id.tvUpcomingDoctor)).setText(a.doctorName);
        ((TextView) findViewById(R.id.tvUpcomingSpec)).setText(a.specialization);
        ((TextView) findViewById(R.id.tvUpcomingDate)).setText(
                DateUtils.isToday(a.date) ? "Today" : DateUtils.pretty(a.date));
        ((TextView) findViewById(R.id.tvUpcomingTime)).setText(DateUtils.time12(a.time));
        UiUtils.bindStatus(findViewById(R.id.tvUpcomingStatus), a.status);
    }

    private void bindTile(int tileId, String label, String caption, @DrawableRes int icon,
                          @ColorRes int tint, @ColorRes int bg, Class<?> target) {
        View tile = findViewById(tileId);
        ((TextView) tile.findViewById(R.id.tileLabel)).setText(label);
        ((TextView) tile.findViewById(R.id.tileCaption)).setText(caption);
        ImageView iv = tile.findViewById(R.id.tileIcon);
        iv.setImageResource(icon);
        UiUtils.tintIcon(iv, tint);
        UiUtils.tintBackground(tile.findViewById(R.id.tileIconWrap), bg);
        tile.setOnClickListener(v -> open(target));
    }

    private void open(Class<?> target) {
        startActivity(new Intent(this, target));
    }
}
