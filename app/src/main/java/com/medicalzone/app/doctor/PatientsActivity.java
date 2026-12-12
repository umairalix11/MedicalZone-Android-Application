package com.medicalzone.app.doctor;

import android.os.Bundle;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.medicalzone.app.BaseActivity;
import com.medicalzone.app.R;
import com.medicalzone.app.adapters.PatientAdapter;
import com.medicalzone.app.database.DoctorDBHelper;
import com.medicalzone.app.models.Patient;
import com.medicalzone.app.utils.UiUtils;

import java.util.List;

/** Patients who have booked the signed-in doctor. */
public class PatientsActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_list);
        setupToolbar("My patients");

        RecyclerView rv = findViewById(R.id.recycler);
        rv.setLayoutManager(new LinearLayoutManager(this));
        PatientAdapter adapter = new PatientAdapter(false, new PatientAdapter.Listener() {
            @Override public void onOpen(Patient p) { showRecord(p); }
            @Override public void onDelete(Patient p) { }
        });
        rv.setAdapter(adapter);
        List<Patient> list = new DoctorDBHelper(this).getPatients(userId());
        adapter.submit(list);
        UiUtils.setupEmpty(findViewById(R.id.emptyState), R.drawable.ic_people, "No patients yet",
                "Patients appear here after they book a visit with you.");
        UiUtils.toggleEmpty(findViewById(R.id.emptyState), rv, list.isEmpty());
    }

    private void showRecord(Patient p) {
        String record = "Age: " + (p.age > 0 ? p.age : "–")
                + "\nGender: " + orDash(p.gender)
                + "\nBlood group: " + orDash(p.bloodGroup)
                + "\nAllergies: " + orDash(p.allergies)
                + "\nPhone: " + orDash(p.phone)
                + "\nVisits with you: " + p.visits;
        new MaterialAlertDialogBuilder(this)
                .setTitle(p.name)
                .setMessage(record)
                .setPositiveButton("Close", null)
                .show();
    }

    static String orDash(String s) {
        return s == null || s.isEmpty() ? "–" : s;
    }
}
