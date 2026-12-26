package com.medicalzone.app.utils;

import android.content.ContentResolver;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ImageDecoder;
import android.graphics.Matrix;
import android.media.ExifInterface;
import android.net.Uri;
import android.os.Build;
import android.view.View;
import android.widget.ImageView;

import com.medicalzone.app.database.MedicineManager;
import com.medicalzone.app.models.Medicine;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Bounded JPEG import and recycled-view-safe catalogue rendering. */
public final class MedicinePhotos {
    private static final int EDGE = 640;
    private static final int MAX_BYTES = 240_000;
    private static final ExecutorService IO = Executors.newFixedThreadPool(2);

    private MedicinePhotos() { }

    public static void inBackground(Runnable work) { IO.execute(work); }

    public static String illustration(Medicine m) {
        String key = (m.name + "_" + m.dosage + "_" + m.manufacturer).toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "_").replaceAll("^_|_$", "");
        return "medicine_illustrations/" + key + ".jpg";
    }

    public static void bind(ImageView image, Medicine medicine, boolean includePhoto) {
        Object request = new Object();
        image.setTag(request);
        image.setImageDrawable(null);
        image.setVisibility(View.GONE);
        if (medicine == null) return;
        Context app = image.getContext().getApplicationContext();
        long id = medicine.id;
        String asset = illustration(medicine);
        inBackground(() -> {
            Bitmap result = null;
            boolean custom = false;
            if (includePhoto) {
                byte[] bytes = new MedicineManager(app).getPhoto(id);
                if (bytes != null) {
                    result = BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
                    custom = result != null;
                }
            }
            if (result == null) {
                try (InputStream in = app.getAssets().open(asset)) {
                    result = BitmapFactory.decodeStream(in);
                } catch (IOException ignored) { /* No illustration for this product. */ }
            }
            Bitmap bitmap = result;
            boolean isPhoto = custom;
            new android.os.Handler(android.os.Looper.getMainLooper()).post(() -> {
                if (image.getTag() != request || bitmap == null) return;
                image.setScaleType(ImageView.ScaleType.FIT_CENTER);
                image.setContentDescription(isPhoto ? "Medicine photo" : "Demo product illustration");
                image.setImageBitmap(bitmap);
                image.setVisibility(View.VISIBLE);
            });
        });
    }

    public static byte[] readJpeg(ContentResolver resolver, Uri uri) throws IOException {
        Bitmap bitmap;
        if (Build.VERSION.SDK_INT >= 28) {
            bitmap = ImageDecoder.decodeBitmap(ImageDecoder.createSource(resolver, uri), (decoder, info, source) -> {
                int w = info.getSize().getWidth(), h = info.getSize().getHeight();
                float ratio = Math.min(1f, (float) EDGE / Math.max(w, h));
                decoder.setTargetSize(Math.max(1, Math.round(w * ratio)), Math.max(1, Math.round(h * ratio)));
                decoder.setAllocator(ImageDecoder.ALLOCATOR_SOFTWARE);
            });
        } else {
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inJustDecodeBounds = true;
            try (InputStream in = resolver.openInputStream(uri)) { BitmapFactory.decodeStream(in, null, options); }
            if (options.outWidth < 1 || options.outHeight < 1) throw new IOException("Invalid image");
            options.inSampleSize = 1;
            while (Math.max(options.outWidth, options.outHeight) / options.inSampleSize > EDGE * 2) {
                options.inSampleSize *= 2;
            }
            options.inJustDecodeBounds = false;
            try (InputStream in = resolver.openInputStream(uri)) { bitmap = BitmapFactory.decodeStream(in, null, options); }
            if (bitmap == null) throw new IOException("Invalid image");
            Matrix transform = new Matrix();
            try (InputStream in = resolver.openInputStream(uri)) {
                if (in != null) {
                    ExifInterface exif = new ExifInterface(in);
                    switch (exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, 1)) {
                        case 2: transform.setScale(-1, 1); break;
                        case 3: transform.setRotate(180); break;
                        case 4: transform.setScale(1, -1); break;
                        case 5: transform.setRotate(90); transform.postScale(-1, 1); break;
                        case 6: transform.setRotate(90); break;
                        case 7: transform.setRotate(270); transform.postScale(-1, 1); break;
                        case 8: transform.setRotate(270); break;
                        default: break;
                    }
                }
            } catch (IOException ignored) { /* Some supported formats have no readable EXIF. */ }
            if (!transform.isIdentity()) {
                bitmap = Bitmap.createBitmap(bitmap, 0, 0, bitmap.getWidth(), bitmap.getHeight(), transform, true);
            }
        }
        float ratio = Math.min(1f, (float) EDGE / Math.max(bitmap.getWidth(), bitmap.getHeight()));
        Bitmap flat = Bitmap.createBitmap(Math.max(1, Math.round(bitmap.getWidth() * ratio)),
                Math.max(1, Math.round(bitmap.getHeight() * ratio)), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(flat);
        canvas.drawColor(Color.WHITE);
        canvas.scale((float) flat.getWidth() / bitmap.getWidth(), (float) flat.getHeight() / bitmap.getHeight());
        canvas.drawBitmap(bitmap, 0, 0, new android.graphics.Paint(android.graphics.Paint.FILTER_BITMAP_FLAG));
        for (int quality : new int[]{86, 70, 52, 38}) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            if (flat.compress(Bitmap.CompressFormat.JPEG, quality, out) && out.size() <= MAX_BYTES) {
                return out.toByteArray();
            }
        }
        throw new IOException("Image too large");
    }
}
