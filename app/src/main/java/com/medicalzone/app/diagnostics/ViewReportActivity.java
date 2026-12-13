package com.medicalzone.app.diagnostics;

import android.content.Intent;
import android.os.Bundle;

import android.view.View;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.medicalzone.app.BaseActivity;
import com.medicalzone.app.R;
import com.medicalzone.app.adapters.ReportAdapter;
import com.medicalzone.app.database.LabManager;
import com.medicalzone.app.models.Report;
import com.medicalzone.app.utils.Constants;
import com.medicalzone.app.utils.UiUtils;

import java.util.List;

/** The patient's PDF reports (lab and scanned), with a shortcut to scan a paper report. */
public class ViewReportActivity extends BaseActivity {
    private ReportAdapter adapter;
    private RecyclerView recycler;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_list);
        setupToolbar("My reports");
        recycler = findViewById(R.id.recycler);
        recycler.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ReportAdapter(r -> {
            Intent i = new Intent(this, PdfViewerActivity.class);
            i.putExtra(Constants.EXTRA_PATH, r.filePath);
            i.putExtra(Constants.EXTRA_TITLE, r.testName);
            startActivity(i);
        });
        recycler.setAdapter(adapter);
        UiUtils.setupEmpty(findViewById(R.id.emptyState), R.drawable.ic_report, "No reports yet",
                "Book a lab test, or scan an old paper report to keep it safe here.");

        recycler.setPadding(0, UiUtils.dp(this, 4), 0, UiUtils.dp(this, 96));
        ExtendedFloatingActionButton fab = findViewById(R.id.fabAdd);
        fab.setText("Scan paper report");
        fab.setIconResource(R.drawable.ic_scan);
        fab.setVisibility(View.VISIBLE);
        fab.setOnClickListener(v -> startActivity(new Intent(this, ScanReportActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        List<Report> list = new LabManager(this).getReports(userId());
        adapter.submit(list);
        UiUtils.toggleEmpty(findViewById(R.id.emptyState), recycler, list.isEmpty());
    }
}
