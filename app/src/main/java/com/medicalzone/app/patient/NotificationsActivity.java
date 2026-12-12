package com.medicalzone.app.patient;

import android.os.Bundle;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.medicalzone.app.BaseActivity;
import com.medicalzone.app.R;
import com.medicalzone.app.adapters.NotificationAdapter;
import com.medicalzone.app.database.AlertsManager;
import com.medicalzone.app.models.AppNotification;
import com.medicalzone.app.utils.UiUtils;

import java.util.List;

/** Alerts for the signed-in user (patients and doctors share this screen). */
public class NotificationsActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_list);
        setupToolbar("Notifications");

        AlertsManager alerts = new AlertsManager(this);
        RecyclerView rv = findViewById(R.id.recycler);
        rv.setLayoutManager(new LinearLayoutManager(this));
        NotificationAdapter adapter = new NotificationAdapter();
        rv.setAdapter(adapter);

        List<AppNotification> list = alerts.getAll(session.getRole(), userId());
        adapter.submit(list);
        UiUtils.setupEmpty(findViewById(R.id.emptyState), R.drawable.ic_bell, "You're all caught up",
                "Appointment updates and order alerts will show up here.");
        UiUtils.toggleEmpty(findViewById(R.id.emptyState), rv, list.isEmpty());

        // Opening the feed marks everything as read; the tint stays until next visit.
        alerts.markAllRead(session.getRole(), userId());
    }
}
