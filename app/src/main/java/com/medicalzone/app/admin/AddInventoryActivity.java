package com.medicalzone.app.admin;

import android.os.Bundle;

import com.medicalzone.app.models.Medicine;

/** Adds a new medicine to the pharmacy catalogue. */
public class AddInventoryActivity extends MedicineFormActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setupToolbar("Add medicine");
    }

    @Override
    protected void onSave() {
        Medicine m = new Medicine();
        if (!read(m)) return;
        if (!saveWithPhoto(m, true)) return;
        toast(m.name + " added to inventory");
        finish();
    }
}
