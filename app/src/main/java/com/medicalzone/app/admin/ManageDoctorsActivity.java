package com.medicalzone.app.admin;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;

import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputLayout;
import com.medicalzone.app.BaseActivity;
import com.medicalzone.app.R;
import com.medicalzone.app.adapters.AdminDoctorAdapter;
import com.medicalzone.app.database.AlertsManager;
import com.medicalzone.app.database.DoctorDBHelper;
import com.medicalzone.app.models.Doctor;
import com.medicalzone.app.utils.Constants;
import com.medicalzone.app.utils.SessionManager;
import com.medicalzone.app.utils.UiUtils;
import com.medicalzone.app.utils.ValidationUtils;

import java.util.List;

/** Full CRUD over doctor accounts plus the verification workflow. */
public class ManageDoctorsActivity extends BaseActivity {
    private DoctorDBHelper db;
    private AdminDoctorAdapter adapter;
    private RecyclerView recycler;
    private TabLayout tabs;
    private boolean showVerified;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tabs_list);
        setupToolbar("Doctors");
        db = new DoctorDBHelper(this);

        recycler = findViewById(R.id.recycler);
        recycler.setLayoutManager(new LinearLayoutManager(this));
        adapter = new AdminDoctorAdapter(new AdminDoctorAdapter.Listener() {
            @Override public void onToggleVerify(Doctor d) { toggleVerify(d); }
            @Override public void onEdit(Doctor d) { showForm(d); }
            @Override public void onDelete(Doctor d) {
                UiUtils.confirm(ManageDoctorsActivity.this, "Delete " + d.displayName() + "?",
                        "Their account and all of their appointments will be removed.", "Delete", () -> {
                            db.delete(d.id);
                            snack("Doctor deleted");
                            refresh();
                        });
            }
        });
        recycler.setAdapter(adapter);

        tabs = findViewById(R.id.tabs);
        tabs.addTab(tabs.newTab());
        tabs.addTab(tabs.newTab());
        tabs.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override public void onTabSelected(TabLayout.Tab t) {
                showVerified = t.getPosition() == 1;
                refresh();
            }
            @Override public void onTabUnselected(TabLayout.Tab t) { }
            @Override public void onTabReselected(TabLayout.Tab t) { }
        });

        ExtendedFloatingActionButton fab = findViewById(R.id.fabAdd);
        fab.setText("Add doctor");
        fab.setVisibility(View.VISIBLE);
        fab.setOnClickListener(v -> showForm(null));
        refresh();
    }

    private void refresh() {
        TabLayout.Tab pending = tabs.getTabAt(0);
        TabLayout.Tab verified = tabs.getTabAt(1);
        if (pending != null) pending.setText("Pending · " + db.countPending());
        if (verified != null) verified.setText("Verified · " + db.count(true));

        List<Doctor> list = db.getByVerification(showVerified);
        adapter.submit(list);
        UiUtils.setupEmpty(findViewById(R.id.emptyState), R.drawable.ic_shield,
                showVerified ? "No verified doctors" : "No pending requests",
                showVerified ? "Verified doctors appear in the patient directory." : "New doctor sign-ups will wait here for review.");
        UiUtils.toggleEmpty(findViewById(R.id.emptyState), recycler, list.isEmpty());
    }

    private void toggleVerify(Doctor d) {
        boolean verify = !d.verified;
        db.setVerified(d.id, verify);
        new AlertsManager(this).add(SessionManager.ROLE_DOCTOR, d.id,
                verify ? "Account verified" : "Account suspended",
                verify ? "You're now visible to patients in the MedicalZone directory."
                        : "Your profile is hidden from patients until an admin re-verifies it.");
        snack(verify ? d.displayName() + " verified" : d.displayName() + " suspended");
        refresh();
    }

    /** Add (doctor == null) or edit dialog. */
    private void showForm(Doctor doctor) {
        boolean editing = doctor != null;
        View v = LayoutInflater.from(this).inflate(R.layout.dialog_doctor_form, null, false);
        TextInputLayout name = v.findViewById(R.id.tilFormName);
        TextInputLayout email = v.findViewById(R.id.tilFormEmail);
        TextInputLayout phone = v.findViewById(R.id.tilFormPhone);
        TextInputLayout spec = v.findViewById(R.id.tilFormSpec);
        TextInputLayout qualification = v.findViewById(R.id.tilFormQualification);
        TextInputLayout experience = v.findViewById(R.id.tilFormExperience);
        TextInputLayout fee = v.findViewById(R.id.tilFormFee);
        TextInputLayout hospital = v.findViewById(R.id.tilFormHospital);
        TextInputLayout password = v.findViewById(R.id.tilFormPassword);
        MaterialAutoCompleteTextView specField = v.findViewById(R.id.actFormSpec);
        specField.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, Constants.SPECIALIZATIONS));

        if (editing) {
            ValidationUtils.setText(name, doctor.name);
            ValidationUtils.setText(email, doctor.email);
            email.setEnabled(false);
            ValidationUtils.setText(phone, doctor.phone);
            specField.setText(doctor.specialization, false);
            ValidationUtils.setText(qualification, doctor.qualification);
            ValidationUtils.setText(experience, String.valueOf(doctor.experience));
            ValidationUtils.setText(fee, String.valueOf((int) doctor.fee));
            ValidationUtils.setText(hospital, doctor.hospital);
            password.setVisibility(View.GONE);
        }

        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle(editing ? "Edit doctor" : "Add doctor")
                .setView(v)
                .setNegativeButton("Cancel", null)
                .setPositiveButton(editing ? "Save" : "Add", null)
                .create();
        dialog.setOnShowListener(x -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(b -> {
            boolean ok = ValidationUtils.required(name, "Required");
            if (!editing) ok &= ValidationUtils.email(email);
            ok &= ValidationUtils.phone(phone);
            ok &= ValidationUtils.positiveNumber(fee, "Required");
            String s = specField.getText() == null ? "" : specField.getText().toString();
            if (s.isEmpty()) {
                spec.setError("Required");
                ok = false;
            }
            if (!editing) ok &= ValidationUtils.password(password);
            if (!ok) return;

            Doctor d = editing ? doctor : new Doctor();
            d.name = ValidationUtils.text(name);
            d.phone = ValidationUtils.text(phone);
            d.specialization = s;
            d.qualification = ValidationUtils.text(qualification);
            d.experience = ValidationUtils.intOf(ValidationUtils.text(experience), 0);
            d.fee = ValidationUtils.doubleOf(ValidationUtils.text(fee), 0);
            d.hospital = ValidationUtils.text(hospital);
            if (d.about == null) d.about = "";
            if (editing) {
                db.update(d);
                snack("Doctor updated");
            } else {
                d.email = ValidationUtils.text(email);
                if (db.insertByAdmin(d, ValidationUtils.text(password)) < 0) {
                    email.setError("Email already registered");
                    return;
                }
                snack(d.displayName() + " added and verified");
            }
            dialog.dismiss();
            refresh();
        }));
        dialog.show();
    }
}
