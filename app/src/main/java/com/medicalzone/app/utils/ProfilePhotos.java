package com.medicalzone.app.utils;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import com.medicalzone.app.database.DBHelperUtils;

/** Optional local avatars, keyed separately by doctor and patient ID. */
public final class ProfilePhotos {
    public enum Role {
        PATIENT("patient_photos"), DOCTOR("doctor_photos");
        final String table;
        Role(String table) { this.table = table; }
    }

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private ProfilePhotos() { }

    public static void save(Context context, Role role, long id, byte[] jpeg) {
        SQLiteDatabase db = DBHelperUtils.getInstance(context).getWritableDatabase();
        if (jpeg == null) {
            db.delete(role.table, "profile_id = ?", new String[]{Long.toString(id)});
            return;
        }
        ContentValues row = new ContentValues();
        row.put("profile_id", id);
        row.put("image", jpeg);
        db.replaceOrThrow(role.table, null, row);
    }

    public static void bind(TextView initials, Role role, long id, String name) {
        UiUtils.bindAvatar(initials, name);
        FrameLayout wrap = (FrameLayout) initials.getParent();
        ImageView photo;
        if (wrap.getChildCount() == 1) {
            photo = new ImageView(wrap.getContext());
            photo.setScaleType(ImageView.ScaleType.CENTER_CROP);
            GradientDrawable circle = new GradientDrawable();
            circle.setShape(GradientDrawable.OVAL);
            circle.setColor(Color.WHITE);
            photo.setBackground(circle);
            photo.setClipToOutline(true);
            photo.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            wrap.addView(photo, new FrameLayout.LayoutParams(-1, -1));
        } else {
            photo = (ImageView) wrap.getChildAt(1);
        }
        Object request = new Object();
        photo.setTag(request);
        photo.setImageDrawable(null);
        photo.setVisibility(View.GONE);
        if (id <= 0) return;
        Context app = wrap.getContext().getApplicationContext();
        MedicinePhotos.inBackground(() -> {
            Bitmap bitmap = null;
            try (Cursor rows = DBHelperUtils.getInstance(app).getReadableDatabase().query(role.table,
                    new String[]{"image"}, "profile_id = ?", new String[]{Long.toString(id)}, null, null, null)) {
                if (rows.moveToFirst()) {
                    byte[] data = rows.getBlob(0);
                    BitmapFactory.Options options = new BitmapFactory.Options();
                    options.inSampleSize = 2;
                    bitmap = BitmapFactory.decodeByteArray(data, 0, data.length, options);
                }
            } catch (android.database.sqlite.SQLiteException ignored) { /* Keep initials. */ }
            Bitmap result = bitmap;
            MAIN.post(() -> {
                if (photo.getTag() != request || result == null) return;
                photo.setImageBitmap(result);
                photo.setVisibility(View.VISIBLE);
            });
        });
    }
}
