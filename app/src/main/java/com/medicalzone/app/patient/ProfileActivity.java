package com.medicalzone.app.patient;

import com.medicalzone.app.utils.ProfilePhotos;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.DrawableRes;

import com.medicalzone.app.BaseActivity;
import com.medicalzone.app.R;
import com.medicalzone.app.appointments.AppointmentsActivity;
import com.medicalzone.app.auth.LoginRegisterActivity;
import com.medicalzone.app.database.AlertsManager;
import com.medicalzone.app.database.PatientDBHelper;
import com.medicalzone.app.diagnostics.ViewReportActivity;
import com.medicalzone.app.models.Patient;
import com.medicalzone.app.pharmacy.OrdersActivity;
import com.medicalzone.app.utils.SessionManager;
import com.medicalzone.app.utils.UiUtils;

/** Patient profile summary, account shortcuts and sign out. */
public class ProfileActivity extends BaseActivity {
    private PatientDBHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);
        setupToolbar("Profile");
        db = new PatientDBHelper(this);

        menu(R.id.rowEdit, R.drawable.ic_edit, "Edit profile", PatientProfileSetup.class);
        menu(R.id.rowAppointments, R.drawable.ic_calendar, "My appointments", AppointmentsActivity.class);
        menu(R.id.rowOrders, R.drawable.ic_receipt, "Order history", OrdersActivity.class);
        menu(R.id.rowReports, R.drawable.ic_report, "Lab reports", ViewReportActivity.class);
        menu(R.id.rowNotifications, R.drawable.ic_bell, "Notifications", NotificationsActivity.class);

        findViewById(R.id.btnLogout).setOnClickListener(v ->
                UiUtils.confirm(this, "Sign out?", "You'll need your email and password to sign back in.",
                        "Sign out", () -> {
                            session.logout();
                            UiUtils.openFresh(this, LoginRegisterActivity.class);
                        }));
    }

    @Override
    protected void onResume() {
        super.onResume();
        Patient p = db.getById(userId());
        if (p == null) return;
        ProfilePhotos.bind(findViewById(R.id.tvProfileAvatar), ProfilePhotos.Role.PATIENT, p.id, p.name);
        ((TextView) findViewById(R.id.tvProfileName)).setText(p.name);
        ((TextView) findViewById(R.id.tvProfileEmail)).setText(p.email);
        ((TextView) findViewById(R.id.tvStatAge)).setText(p.age > 0 ? String.valueOf(p.age) : "–");
        ((TextView) findViewById(R.id.tvStatBlood)).setText(p.bloodGroup.isEmpty() ? "–" : p.bloodGroup);
        ((TextView) findViewById(R.id.tvStatGender)).setText(p.gender.isEmpty() ? "–" : p.gender);
        info(R.id.rowPhone, R.drawable.ic_phone, "Phone", p.phone);
        info(R.id.rowAddress, R.drawable.ic_location, "Delivery address", p.address);
        info(R.id.rowAllergies, R.drawable.ic_warning, "Allergies", p.allergies);

        int unread = new AlertsManager(this).unreadCount(SessionManager.ROLE_PATIENT, p.id);
        TextView badge = findViewById(R.id.rowNotifications).findViewById(R.id.menuBadge);
        badge.setVisibility(unread > 0 ? View.VISIBLE : View.GONE);
        badge.setText(String.valueOf(unread));
    }

    private void info(int rowId, @DrawableRes int icon, String label, String value) {
        View row = findViewById(rowId);
        ((ImageView) row.findViewById(R.id.infoIcon)).setImageResource(icon);
        ((TextView) row.findViewById(R.id.infoLabel)).setText(label);
        ((TextView) row.findViewById(R.id.infoValue)).setText(value == null || value.isEmpty() ? "Not added" : value);
    }

    private void menu(int rowId, @DrawableRes int icon, String title, Class<?> target) {
        View row = findViewById(rowId);
        ((ImageView) row.findViewById(R.id.menuIcon)).setImageResource(icon);
        ((TextView) row.findViewById(R.id.menuTitle)).setText(title);
        row.setOnClickListener(v -> startActivity(new Intent(this, target)));
    }
}
