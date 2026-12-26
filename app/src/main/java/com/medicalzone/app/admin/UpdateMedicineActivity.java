package com.medicalzone.app.admin;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import com.medicalzone.app.R;
import com.medicalzone.app.models.Medicine;
import com.medicalzone.app.utils.Constants;
import com.medicalzone.app.utils.UiUtils;
import com.medicalzone.app.utils.ValidationUtils;

/** Edits medicine details, restocks quickly, or deletes the product. */
public class UpdateMedicineActivity extends MedicineFormActivity {
    private Medicine medicine;
    private TextView currentStock;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setupToolbar("Update medicine");
        medicine = inventory.getById(getIntent().getLongExtra(Constants.EXTRA_ID, -1));
        if (medicine == null) {
            toast("Medicine not found");
            finish();
            return;
        }
        fill(medicine);

        findViewById(R.id.restockPanel).setVisibility(View.VISIBLE);
        currentStock = findViewById(R.id.tvCurrentStock);
        currentStock.setText(String.valueOf(medicine.stock));
        findViewById(R.id.btnRestock10).setOnClickListener(v -> restock(10));
        findViewById(R.id.btnRestock50).setOnClickListener(v -> restock(50));

        View delete = findViewById(R.id.btnDeleteMedicine);
        delete.setVisibility(View.VISIBLE);
        delete.setOnClickListener(v -> UiUtils.confirm(this, "Delete " + medicine.name + "?",
                "It will be removed from the store and from every cart.", "Delete", () -> {
                    inventory.delete(medicine.id);
                    toast(medicine.name + " deleted");
                    finish();
                }));
    }

    /** Adds stock immediately and keeps the form's stock field in sync. */
    private void restock(int amount) {
        inventory.restock(medicine.id, amount);
        medicine.stock += amount;
        currentStock.setText(String.valueOf(medicine.stock));
        UiUtils.pop(currentStock);
        ValidationUtils.setText(tilStock, String.valueOf(medicine.stock));
        snack("+" + amount + " units added");
    }

    @Override
    protected void onSave() {
        if (!read(medicine)) return;
        if (!saveWithPhoto(medicine, false)) return;
        toast("Saved");
        finish();
    }
}
