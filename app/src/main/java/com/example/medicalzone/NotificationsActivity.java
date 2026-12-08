package com.example.medicalzone;

import android.database.Cursor;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

public class NotificationsActivity extends AppCompatActivity {

    private NotificationsDBHelper notificationsDBHelper;
    private SessionManager sessionManager;
    private NotificationAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notifications);

        notificationsDBHelper = new NotificationsDBHelper(this);
        sessionManager = new SessionManager(this);

        RecyclerView recyclerView = findViewById(R.id.recyclerViewNotifications);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        long userId = sessionManager.getUserId();
        Cursor cursor = notificationsDBHelper.getNotificationsForUser(userId);
        adapter = new NotificationAdapter(this, cursor);
        recyclerView.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (adapter != null && notificationsDBHelper != null) {
            long userId = sessionManager.getUserId();
            adapter.swapCursor(notificationsDBHelper.getNotificationsForUser(userId));
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (notificationsDBHelper != null) {
            notificationsDBHelper.close();
        }
    }
}
