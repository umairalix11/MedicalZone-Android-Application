package com.example.medicalzone;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class AdminDashboardActivity extends AppCompatActivity {

    private DoctorDBHelper doctorDBHelper;
    private PatientDBHelper patientDBHelper;
    private MedicineManager medicineManager;

    private TextView tvDoctorCount, tvPatientCount, tvMedicineCount;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        doctorDBHelper = new DoctorDBHelper(this);
        patientDBHelper = new PatientDBHelper(this);
        medicineManager = new MedicineManager(this);

        tvDoctorCount = findViewById(R.id.tvDoctorCount);
        tvPatientCount = findViewById(R.id.tvPatientCount);
        tvMedicineCount = findViewById(R.id.tvMedicineCount);

        Button btnManageInventory = findViewById(R.id.btnManageInventory);
        Button btnManageDoctors = findViewById(R.id.btnManageDoctors);
        Button btnManagePatients = findViewById(R.id.btnManagePatients);
        Button btnLogout = findViewById(R.id.btnLogout);

        btnManageInventory.setOnClickListener(v -> startActivity(new Intent(this, ManageInventoryActivity.class)));
        btnManageDoctors.setOnClickListener(v -> startActivity(new Intent(this, ManageDoctorsActivity.class)));
        btnManagePatients.setOnClickListener(v -> startActivity(new Intent(this, ManagePatientsActivity.class)));

        SessionManager sessionManager = new SessionManager(this);
        btnLogout.setOnClickListener(v -> {
            sessionManager.logout();
            startActivity(new Intent(this, LoginRegisterActivity.class));
            finish();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadCounts();
    }

    private void loadCounts() {
        int docCount = doctorDBHelper.getDoctorCount();
        int patCount = patientDBHelper.getPatientCount();
        int medCount = medicineManager.getMedicineCount();

        tvDoctorCount.setText(String.valueOf(docCount));
        tvPatientCount.setText(String.valueOf(patCount));
        tvMedicineCount.setText(String.valueOf(medCount));
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (doctorDBHelper != null) doctorDBHelper.close();
        if (patientDBHelper != null) patientDBHelper.close();
        if (medicineManager != null) medicineManager.close();
    }
}
