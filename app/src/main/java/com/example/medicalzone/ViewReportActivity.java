package com.example.medicalzone;

import android.database.Cursor;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

public class ViewReportActivity extends AppCompatActivity {

    private ReportDBHelper reportDBHelper;
    private SessionManager sessionManager;
    private ReportAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_report);

        reportDBHelper = new ReportDBHelper(this);
        sessionManager = new SessionManager(this);

        RecyclerView recyclerView = findViewById(R.id.recyclerViewReports);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        long userId = sessionManager.getUserId();
        Cursor cursor = reportDBHelper.getReportsForUser(userId);
        adapter = new ReportAdapter(this, cursor);
        recyclerView.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (adapter != null && reportDBHelper != null) {
            long userId = sessionManager.getUserId();
            adapter.swapCursor(reportDBHelper.getReportsForUser(userId));
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (reportDBHelper != null) {
            reportDBHelper.close();
        }
    }
}
