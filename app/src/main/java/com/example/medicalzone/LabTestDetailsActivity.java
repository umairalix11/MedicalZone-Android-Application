package com.example.medicalzone;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class LabTestDetailsActivity extends AppCompatActivity {

    private LabTestManager labTestManager;
    private ReportDBHelper reportDBHelper;
    private NotificationsDBHelper notificationsDBHelper;
    private SessionManager sessionManager;
    private long testId = -1;
    private String testName = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lab_test_details);

        labTestManager = new LabTestManager(this);
        reportDBHelper = new ReportDBHelper(this);
        notificationsDBHelper = new NotificationsDBHelper(this);
        sessionManager = new SessionManager(this);

        testId = getIntent().getLongExtra("TEST_ID", -1);

        TextView tvName = findViewById(R.id.tvTestName);
        TextView tvPrice = findViewById(R.id.tvPrice);
        TextView tvPreparation = findViewById(R.id.tvPreparation);
        TextView tvDescription = findViewById(R.id.tvDescription);
        Button btnBookTest = findViewById(R.id.btnBookTest);

        if (testId != -1) {
            Cursor cursor = labTestManager.getTestById(testId);
            if (cursor != null && cursor.moveToFirst()) {
                int nameIdx = cursor.getColumnIndex(LabTestManager.COLUMN_NAME);
                int priceIdx = cursor.getColumnIndex(LabTestManager.COLUMN_PRICE);
                int prepIdx = cursor.getColumnIndex(LabTestManager.COLUMN_PREP);
                int descIdx = cursor.getColumnIndex(LabTestManager.COLUMN_DESC);

                testName = nameIdx != -1 ? cursor.getString(nameIdx) : "Lab Test";
                double price = priceIdx != -1 ? cursor.getDouble(priceIdx) : 0.0;
                String prep = prepIdx != -1 ? cursor.getString(prepIdx) : "";
                String desc = descIdx != -1 ? cursor.getString(descIdx) : "";

                tvName.setText(testName);
                tvPrice.setText(String.format("$%.2f", price));
                tvPreparation.setText(prep);
                tvDescription.setText(desc);

                cursor.close();
            }
        }

        btnBookTest.setOnClickListener(v -> {
            long userId = sessionManager.getUserId();
            String currentDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

            long reportId = reportDBHelper.addReport(userId, testName + " Report", currentDate, "sample_report.pdf");
            if (reportId != -1) {
                notificationsDBHelper.addNotification(userId, "Lab Test Booked", "Your test '" + testName + "' has been booked. Report will be available soon.");
                Toast.makeText(this, "Lab test booked successfully!", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Failed to book lab test", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (labTestManager != null) labTestManager.close();
        if (reportDBHelper != null) reportDBHelper.close();
        if (notificationsDBHelper != null) notificationsDBHelper.close();
    }
}
