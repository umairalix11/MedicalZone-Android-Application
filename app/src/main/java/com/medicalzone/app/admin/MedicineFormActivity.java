package com.medicalzone.app.admin;

import android.os.Bundle;
import android.widget.ArrayAdapter;

import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputLayout;
import com.medicalzone.app.BaseActivity;
import com.medicalzone.app.R;
import com.medicalzone.app.database.InventoryManager;
import com.medicalzone.app.models.Medicine;
import com.medicalzone.app.utils.Constants;
import com.medicalzone.app.utils.ValidationUtils;

/** Shared form for adding and updating medicines. */
public abstract class MedicineFormActivity extends BaseActivity {
    protected InventoryManager inventory;
    protected TextInputLayout tilName, tilCategory, tilDosage, tilMaker, tilPrice, tilStock, tilDescription;
    protected MaterialAutoCompleteTextView actCategory;
    protected MaterialSwitch switchRx;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_medicine_form);
        inventory = new InventoryManager(this);
        tilName = findViewById(R.id.tilMedName);
        tilCategory = findViewById(R.id.tilMedCategory);
        tilDosage = findViewById(R.id.tilMedDosage);
        tilMaker = findViewById(R.id.tilMedMaker);
        tilPrice = findViewById(R.id.tilMedPrice);
        tilStock = findViewById(R.id.tilMedStock);
        tilDescription = findViewById(R.id.tilMedDescription);
        actCategory = findViewById(R.id.actMedCategory);
        switchRx = findViewById(R.id.switchRx);
        actCategory.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, Constants.MEDICINE_CATEGORIES));
        ValidationUtils.clearErrorsOnType(tilName, tilDosage, tilPrice, tilStock);
        findViewById(R.id.btnSaveMedicine).setOnClickListener(v -> onSave());
    }

    protected void fill(Medicine m) {
        ValidationUtils.setText(tilName, m.name);
        actCategory.setText(m.category, false);
        ValidationUtils.setText(tilDosage, m.dosage);
        ValidationUtils.setText(tilMaker, m.manufacturer);
        ValidationUtils.setText(tilPrice, String.valueOf((int) Math.round(m.price)));
        ValidationUtils.setText(tilStock, String.valueOf(m.stock));
        ValidationUtils.setText(tilDescription, m.description);
        switchRx.setChecked(m.requiresRx);
    }

    /** Validates the form and copies it into {@code target}. @return false when invalid. */
    protected boolean read(Medicine target) {
        boolean ok = ValidationUtils.required(tilName, "Enter the medicine name");
        ok &= ValidationUtils.required(tilDosage, "Enter strength and pack size");
        ok &= ValidationUtils.positiveNumber(tilPrice, "Enter a price");
        int stock = ValidationUtils.intOf(ValidationUtils.text(tilStock), -1);
        if (stock < 0) {
            tilStock.setError("Enter 0 or more");
            ok = false;
        }
        String category = actCategory.getText() == null ? "" : actCategory.getText().toString();
        if (category.isEmpty()) {
            tilCategory.setError("Pick a category");
            ok = false;
        } else {
            tilCategory.setError(null);
        }
        if (!ok) return false;
        target.name = ValidationUtils.text(tilName);
        target.category = category;
        target.dosage = ValidationUtils.text(tilDosage);
        target.manufacturer = ValidationUtils.text(tilMaker);
        target.price = ValidationUtils.doubleOf(ValidationUtils.text(tilPrice), 0);
        target.stock = stock;
        target.description = ValidationUtils.text(tilDescription);
        target.requiresRx = switchRx.isChecked();
        return true;
    }

    protected abstract void onSave();
}
