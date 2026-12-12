package com.medicalzone.app.diagnostics;

import android.content.Intent;
import android.os.Bundle;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.medicalzone.app.BaseActivity;
import com.medicalzone.app.R;
import com.medicalzone.app.adapters.ReportAdapter;
import com.medicalzone.app.database.LabManager;
import com.medicalzone.app.models.Report;
import com.medicalzone.app.utils.Constants;
import com.medicalzone.app.utils.UiUtils;

import java.util.List;

/** List of the patient's diagnostic PDF reports. */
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
                "Book a lab test and your PDF report will appear here.");
    }

    @Override
    protected void onResume() {
        super.onResume();
        List<Report> list = new LabManager(this).getReports(userId());
        adapter.submit(list);
        UiUtils.toggleEmpty(findViewById(R.id.emptyState), recycler, list.isEmpty());
    }
}
