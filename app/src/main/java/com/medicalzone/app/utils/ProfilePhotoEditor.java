package com.medicalzone.app.utils;

import android.content.Context;
import android.net.Uri;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;
import com.medicalzone.app.R;

import java.io.IOException;

/** Register as an Activity field, then attach after the signed-in profile loads. */
public final class ProfilePhotoEditor {
    private final AppCompatActivity activity;
    private final ActivityResultLauncher<String[]> picker;
    private TextView initials;
    private MaterialButton button;
    private ProfilePhotos.Role role;
    private long id;
    private String name;

    public ProfilePhotoEditor(AppCompatActivity activity) {
        this.activity = activity;
        picker = activity.registerForActivityResult(new ActivityResultContracts.OpenDocument(), uri -> {
            if (uri != null && initials != null) change(uri);
        });
    }

    public void attach(TextView initials, ProfilePhotos.Role role, long id, String name) {
        this.initials = initials;
        this.role = role;
        this.id = id;
        this.name = name;
        button = activity.findViewById(R.id.btnProfilePhoto);
        button.setOnClickListener(v -> new MaterialAlertDialogBuilder(activity)
                .setTitle("Profile photo")
                .setItems(new String[]{"Choose or replace photo", "Remove photo"}, (d, which) -> {
                    if (which == 0) picker.launch(new String[]{"image/*"});
                    else change(null);
                }).show());
        refresh();
    }

    public void refresh() {
        if (initials != null) ProfilePhotos.bind(initials, role, id, name);
    }

    public void setName(String name) {
        this.name = name;
        if (initials != null) UiUtils.bindAvatar(initials, name);
    }

    private void change(Uri uri) {
        button.setEnabled(false);
        Context app = activity.getApplicationContext();
        MedicinePhotos.inBackground(() -> {
            boolean saved;
            try {
                ProfilePhotos.save(app, role, id, uri == null ? null : MedicinePhotos.readJpeg(app.getContentResolver(), uri));
                saved = true;
            } catch (IOException | RuntimeException e) {
                saved = false;
            }
            boolean success = saved;
            activity.runOnUiThread(() -> {
                if (activity.isDestroyed() || activity.isFinishing()) return;
                button.setEnabled(true);
                refresh();
                Snackbar.make(button, success ? (uri == null ? "Photo removed" : "Photo saved")
                        : "Couldn't update the photo. Try another image.", Snackbar.LENGTH_SHORT).show();
            });
        });
    }
}
