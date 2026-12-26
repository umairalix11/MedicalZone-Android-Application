package com.medicalzone.app.admin;

import android.os.Bundle;
import android.database.sqlite.SQLiteException;
import android.graphics.BitmapFactory;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;

import com.google.android.material.button.MaterialButton;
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
import com.medicalzone.app.utils.MedicinePhotos;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;

/** Shared form for adding and updating medicines. */
public abstract class MedicineFormActivity extends BaseActivity {
    protected InventoryManager inventory;
    protected TextInputLayout tilName, tilCategory, tilDosage, tilMaker, tilPrice, tilStock, tilDescription;
    protected MaterialAutoCompleteTextView actCategory;
    protected MaterialSwitch switchRx;
    private ImageView photoPreview;
    private MaterialButton choosePhoto, removePhoto, saveButton;
    private TextView photoStatus;
    private Medicine originalMedicine;
    private boolean originalHasPhoto, photoChanged;
    private File pendingPhoto;
    private final ActivityResultLauncher<String[]> picker = registerForActivityResult(
            new ActivityResultContracts.OpenDocument(), this::importPhoto);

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
        saveButton = findViewById(R.id.btnSaveMedicine);
        saveButton.setOnClickListener(v -> onSave());
        photoPreview = findViewById(R.id.medicinePhotoPreview);
        photoStatus = findViewById(R.id.medicinePhotoStatus);
        choosePhoto = findViewById(R.id.btnChooseMedicinePhoto);
        removePhoto = findViewById(R.id.btnRemoveMedicinePhoto);
        if (savedInstanceState != null) {
            photoChanged = savedInstanceState.getBoolean("medicinePhotoChanged");
            String filename = savedInstanceState.getString("pendingMedicinePhoto");
            if (filename != null) {
                File restored = new File(getCacheDir(), filename);
                if (restored.isFile()) pendingPhoto = restored;
                else photoChanged = false;
            }
        }
        choosePhoto.setOnClickListener(v -> picker.launch(new String[]{"image/*"}));
        removePhoto.setOnClickListener(v -> {
            discardPending();
            photoChanged = originalHasPhoto;
            refreshPhoto();
        });
        refreshPhoto();
    }

    protected void fill(Medicine m) {
        originalMedicine = m;
        originalHasPhoto = inventory.hasPhoto(m.id);
        refreshPhoto();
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

    private void importPhoto(android.net.Uri uri) {
        if (uri == null) return;
        choosePhoto.setEnabled(false);
        removePhoto.setEnabled(false);
        saveButton.setEnabled(false);
        photoStatus.setText("Preparing photo…");
        MedicinePhotos.inBackground(() -> {
            File temp = null;
            try {
                byte[] jpg = MedicinePhotos.readJpeg(getContentResolver(), uri);
                temp = File.createTempFile("medicine_", ".jpg", getCacheDir());
                try (FileOutputStream out = new FileOutputStream(temp)) { out.write(jpg); }
            } catch (IOException | RuntimeException e) {
                if (temp != null) temp.delete();
                temp = null;
            }
            File result = temp;
            runOnUiThread(() -> {
                if (isDestroyed() || isFinishing()) {
                    if (result != null) result.delete();
                    return;
                }
                if (result != null) {
                    discardPending();
                    pendingPhoto = result;
                    photoChanged = true;
                } else {
                    snack("Couldn't read that image. Try a different photo.");
                }
                choosePhoto.setEnabled(true);
                removePhoto.setEnabled(true);
                saveButton.setEnabled(true);
                refreshPhoto();
            });
        });
    }

    private void refreshPhoto() {
        boolean showCustom = pendingPhoto != null || (!photoChanged && originalHasPhoto);
        if (pendingPhoto != null) {
            photoPreview.setTag(new Object()); // Supersede any in-flight preview load.
            photoPreview.setImageBitmap(BitmapFactory.decodeFile(pendingPhoto.getPath()));
            photoPreview.setContentDescription("Selected medicine photo");
            photoPreview.setVisibility(View.VISIBLE);
        } else {
            MedicinePhotos.bind(photoPreview, originalMedicine, showCustom);
        }
        choosePhoto.setText(showCustom ? "Replace photo" : "Choose photo");
        removePhoto.setVisibility(showCustom ? View.VISIBLE : View.GONE);
        photoStatus.setText(photoChanged ? (showCustom ? "New photo selected. Save to apply."
                : "Custom photo will be removed on save.") : "Optional • Choose a clear photo of this product.");
    }

    protected boolean saveWithPhoto(Medicine m, boolean isNew) {
        try {
            byte[] bytes = pendingPhoto == null ? null : Files.readAllBytes(pendingPhoto.toPath());
            return isNew ? inventory.add(m, bytes) > 0 : inventory.update(m, photoChanged, bytes);
        } catch (IOException | SQLiteException e) {
            snack("Couldn't save the medicine. Check the photo and try again.");
            return false;
        }
    }

    private void discardPending() {
        if (pendingPhoto != null) pendingPhoto.delete();
        pendingPhoto = null;
    }

    @Override protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putBoolean("medicinePhotoChanged", photoChanged);
        if (pendingPhoto != null) outState.putString("pendingMedicinePhoto", pendingPhoto.getName());
    }

    @Override protected void onDestroy() {
        if (isFinishing()) discardPending();
        super.onDestroy();
    }

    protected abstract void onSave();
}
