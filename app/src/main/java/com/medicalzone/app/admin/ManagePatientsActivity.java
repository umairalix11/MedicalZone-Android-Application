package com.medicalzone.app.admin;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.TextView;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.medicalzone.app.BaseActivity;
import com.medicalzone.app.R;
import com.medicalzone.app.adapters.PatientAdapter;
import com.medicalzone.app.database.PatientDBHelper;
import com.medicalzone.app.models.Patient;
import com.medicalzone.app.utils.DateUtils;
import com.medicalzone.app.utils.UiUtils;

import java.util.List;

/** Patient record oversight: search, inspect and delete accounts. */
public class ManagePatientsActivity extends BaseActivity {
    private PatientDBHelper db;
    private PatientAdapter adapter;
    private RecyclerView recycler;
    private TextView caption;
    private String query = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search_list);
        setupToolbar("Patients");
        db = new PatientDBHelper(this);
        caption = findViewById(R.id.tvListCaption);

        recycler = findViewById(R.id.recycler);
        recycler.setLayoutManager(new LinearLayoutManager(this));
        adapter = new PatientAdapter(true, new PatientAdapter.Listener() {
            @Override public void onOpen(Patient p) { showRecord(p); }
            @Override public void onDelete(Patient p) {
                UiUtils.confirm(ManagePatientsActivity.this, "Delete " + p.name + "?",
                        "Their appointments, orders and reports will be removed permanently.", "Delete", () -> {
                            db.delete(p.id);
                            snack("Patient deleted");
                            refresh();
                        });
            }
        });
        recycler.setAdapter(adapter);
        UiUtils.setupEmpty(findViewById(R.id.emptyState), R.drawable.ic_people, "No patients found",
                "Registered patients will be listed here.");

        EditText search = findViewById(R.id.tilSearchInput);
        search.setHint("Search by name, email or phone");
        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void afterTextChanged(Editable s) {
                query = s.toString();
                refresh();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        refresh();
    }

    private void refresh() {
        List<Patient> list = db.getAll(query);
        adapter.submit(list);
        caption.setText(list.size() == 1 ? "1 patient" : list.size() + " patients");
        UiUtils.toggleEmpty(findViewById(R.id.emptyState), recycler, list.isEmpty());
    }

    private void showRecord(Patient p) {
        String record = "Email: " + p.email
                + "\nPhone: " + dash(p.phone)
                + "\nAge / gender: " + (p.age > 0 ? p.age : "–") + " / " + dash(p.gender)
                + "\nBlood group: " + dash(p.bloodGroup)
                + "\nAllergies: " + dash(p.allergies)
                + "\nAddress: " + dash(p.address)
                + "\nAppointments: " + p.visits
                + "\nJoined: " + (p.createdAt.isEmpty() ? "–" : DateUtils.stampPretty(p.createdAt));
        new MaterialAlertDialogBuilder(this).setTitle(p.name).setMessage(record)
                .setPositiveButton("Close", null).show();
    }

    private static String dash(String s) {
        return s == null || s.isEmpty() ? "–" : s;
    }
}
