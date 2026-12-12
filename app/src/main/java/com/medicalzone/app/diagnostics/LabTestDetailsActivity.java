package com.medicalzone.app.diagnostics;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.medicalzone.app.BaseActivity;
import com.medicalzone.app.R;
import com.medicalzone.app.database.AlertsManager;
import com.medicalzone.app.database.LabManager;
import com.medicalzone.app.database.PatientDBHelper;
import com.medicalzone.app.models.LabTest;
import com.medicalzone.app.models.Patient;
import com.medicalzone.app.utils.Constants;
import com.medicalzone.app.utils.DateUtils;
import com.medicalzone.app.utils.ReportGenerator;
import com.medicalzone.app.utils.SessionManager;
import com.medicalzone.app.utils.UiUtils;

import java.io.File;
import java.util.List;

/** Test preparation details and booking. Booking produces a demo PDF report. */
public class LabTestDetailsActivity extends BaseActivity {
    private LabManager labs;
    private LabTest test;
    private String date;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lab_test_details);
        setupToolbar("Test details");
        labs = new LabManager(this);
        test = labs.getTest(getIntent().getLongExtra(Constants.EXTRA_ID, -1));
        if (test == null) {
            finish();
            return;
        }

        ((TextView) findViewById(R.id.tvTestCategory)).setText(test.category);
        ((TextView) findViewById(R.id.tvTestName)).setText(test.name);
        ((TextView) findViewById(R.id.tvTestPrice)).setText(UiUtils.money(test.price));
        ((TextView) findViewById(R.id.tvTestDuration)).setText(test.duration);
        info(R.id.rowAbout, R.drawable.ic_info, "About this test", test.description);
        info(R.id.rowPrep, R.drawable.ic_warning, test.fasting ? "Preparation · fasting required" : "Preparation",
                test.preparation);
        info(R.id.rowIncludes, R.drawable.ic_flask, "Includes " + test.parameterNames().length + " parameters",
                android.text.TextUtils.join(", ", test.parameterNames()));

        ChipGroup dates = findViewById(R.id.chipTestDates);
        dates.setOnCheckedStateChangeListener((g, ids) -> {
            if (!ids.isEmpty()) date = (String) g.findViewById(ids.get(0)).getTag();
        });
        List<String> days = DateUtils.nextDays(5);
        for (int i = 0; i < days.size(); i++) {
            Chip chip = (Chip) LayoutInflater.from(this).inflate(R.layout.item_chip_slot, dates, false);
            chip.setId(View.generateViewId());
            chip.setTag(days.get(i));
            chip.setText(DateUtils.dayName(days.get(i)) + "  " + DateUtils.dayNumber(days.get(i)));
            dates.addView(chip);
            if (i == 0) chip.setChecked(true);
        }

        MaterialButton book = findViewById(R.id.btnBookTest);
        book.setText("Book test · " + UiUtils.money(test.price));
        book.setOnClickListener(v -> bookTest());
    }

    private void bookTest() {
        Patient p = new PatientDBHelper(this).getById(userId());
        if (p == null || date == null) return;
        labs.bookTest(p.id, test.id, date);
        String message;
        try {
            // Demo flow: the lab "processes" the sample instantly and the PDF is ready.
            File pdf = ReportGenerator.generate(this, p, test, date);
            labs.addReport(p.id, "Lab report", test.name, date, pdf.getAbsolutePath());
            message = "Sample collection on " + DateUtils.pretty(date) + ".\nYour demo report is ready in My Reports.";
        } catch (Exception e) {
            message = "Sample collection on " + DateUtils.pretty(date) + ".";
        }
        new AlertsManager(this).add(SessionManager.ROLE_PATIENT, p.id, "Lab test booked",
                test.name + " · " + DateUtils.pretty(date));
        UiUtils.showSuccess(this, "Test booked", message, () -> {
            startActivity(new Intent(this, ViewReportActivity.class));
            finish();
        });
    }

    private void info(int rowId, int icon, String label, String value) {
        View row = findViewById(rowId);
        ((ImageView) row.findViewById(R.id.infoIcon)).setImageResource(icon);
        ((TextView) row.findViewById(R.id.infoLabel)).setText(label);
        ((TextView) row.findViewById(R.id.infoValue)).setText(value);
    }
}
