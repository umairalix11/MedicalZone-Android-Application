package com.medicalzone.app.diagnostics;

import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.ImageDecoder;
import android.graphics.Rect;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputLayout;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.text.Text;
import com.google.mlkit.vision.text.TextRecognition;
import com.google.mlkit.vision.text.TextRecognizer;
import com.google.mlkit.vision.text.latin.TextRecognizerOptions;
import com.medicalzone.app.BaseActivity;
import com.medicalzone.app.R;
import com.medicalzone.app.database.AlertsManager;
import com.medicalzone.app.database.LabManager;
import com.medicalzone.app.database.PatientDBHelper;
import com.medicalzone.app.models.Patient;
import com.medicalzone.app.models.Report;
import com.medicalzone.app.utils.Constants;
import com.medicalzone.app.utils.DateUtils;
import com.medicalzone.app.utils.ReportGenerator;
import com.medicalzone.app.utils.ReportParser;
import com.medicalzone.app.utils.SessionManager;
import com.medicalzone.app.utils.UiUtils;
import com.medicalzone.app.utils.ValidationUtils;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Digitises a printed lab report:
 * photo (camera or gallery) → Google ML Kit text recognition (on-device) →
 * {@link ReportParser} rebuilds the results table → user reviews/corrects → PDF saved to My Reports.
 */
public class ScanReportActivity extends BaseActivity {
    private static final int MAX_SIDE = 2000;

    private final ExecutorService worker = Executors.newSingleThreadExecutor();
    private TextRecognizer recognizer;
    private ActivityResultLauncher<Uri> takePicture;
    private ActivityResultLauncher<String> pickImage;

    private View pickPanel, previewPanel, resultsPanel, bottomBar, scanLine, scanGlow, progress, noValuesBanner;
    private View valuesHeader, valuesHint, valuesCard, rawCard;
    private ImageView preview;
    private TextView status, valuesCount, rawTextView;
    private LinearLayout valuesList;
    private TextInputLayout tilTitle;
    private MaterialButton save, toggleRaw;
    private ObjectAnimator scanAnim;

    private Uri cameraUri;
    private Bitmap photo;
    private String rawText = "";
    private final List<ReportParser.Row> rows = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_scan_report);
        setupToolbar("Scan paper report");
        recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS);

        takePicture = registerForActivityResult(new ActivityResultContracts.TakePicture(), ok -> {
            if (Boolean.TRUE.equals(ok) && cameraUri != null) process(cameraUri);
        });
        pickImage = registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
            if (uri != null) process(uri);
        });

        pickPanel = findViewById(R.id.pickPanel);
        previewPanel = findViewById(R.id.previewPanel);
        resultsPanel = findViewById(R.id.resultsPanel);
        bottomBar = findViewById(R.id.scanBottomBar);
        preview = findViewById(R.id.ivScanPreview);
        scanLine = findViewById(R.id.scanLine);
        scanGlow = findViewById(R.id.scanGlow);
        progress = findViewById(R.id.progressScan);
        status = findViewById(R.id.tvScanStatus);
        noValuesBanner = findViewById(R.id.noValuesBanner);
        valuesHeader = findViewById(R.id.valuesHeader);
        valuesHint = findViewById(R.id.tvValuesHint);
        valuesCard = findViewById(R.id.valuesCard);
        valuesCount = findViewById(R.id.tvValuesCount);
        valuesList = findViewById(R.id.valuesList);
        rawCard = findViewById(R.id.rawCard);
        rawTextView = findViewById(R.id.tvRawText);
        tilTitle = findViewById(R.id.tilScanTitle);
        save = findViewById(R.id.btnSaveScan);
        toggleRaw = findViewById(R.id.btnToggleRaw);

        findViewById(R.id.btnTakePhoto).setOnClickListener(v -> openCamera());
        findViewById(R.id.btnPickGallery).setOnClickListener(v -> openGallery());
        findViewById(R.id.btnRetake).setOnClickListener(v -> openCamera());
        toggleRaw.setOnClickListener(v -> {
            boolean show = rawCard.getVisibility() != View.VISIBLE;
            rawCard.setVisibility(show ? View.VISIBLE : View.GONE);
            toggleRaw.setText(show ? "Hide scanned text" : "Show scanned text");
        });
        save.setOnClickListener(v -> saveReport());
        ValidationUtils.clearErrorsOnType(tilTitle);
        UiUtils.staggerIn(pickPanel);
    }

    // ---------- Input ----------

    private void openCamera() {
        try {
            File dir = new File(getCacheDir(), "scans");
            if (!dir.exists() && !dir.mkdirs()) throw new IOException("No cache folder");
            File file = new File(dir, "scan_" + System.currentTimeMillis() + ".jpg");
            cameraUri = FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", file);
            takePicture.launch(cameraUri);
        } catch (IOException | ActivityNotFoundException | IllegalArgumentException e) {
            snack("No camera app found. Choose a photo from the gallery instead.");
        }
    }

    private void openGallery() {
        try {
            pickImage.launch("image/*");
        } catch (ActivityNotFoundException e) {
            snack("No gallery app found on this device.");
        }
    }

    // ---------- OCR ----------

    private void process(Uri uri) {
        showScanning();
        worker.execute(() -> {
            try {
                Bitmap bmp = decode(uri);
                runOnUiThread(() -> {
                    if (isFinishing()) return;
                    photo = bmp;
                    preview.setImageBitmap(bmp);
                    recognizer.process(InputImage.fromBitmap(bmp, 0))
                            .addOnSuccessListener(this::onTextRecognised)
                            .addOnFailureListener(e -> onScanFailed());
                });
            } catch (Exception e) {
                runOnUiThread(this::onScanFailed);
            }
        });
    }

    /** Decodes the photo at most 2000px on its longest side, honouring EXIF rotation on API 28+. */
    private Bitmap decode(Uri uri) throws IOException {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            ImageDecoder.Source source = ImageDecoder.createSource(getContentResolver(), uri);
            return ImageDecoder.decodeBitmap(source, (decoder, info, src) -> {
                int w = info.getSize().getWidth();
                int h = info.getSize().getHeight();
                float scale = Math.min(1f, (float) MAX_SIDE / Math.max(w, h));
                decoder.setTargetSize(Math.max(1, Math.round(w * scale)), Math.max(1, Math.round(h * scale)));
                // Software bitmaps can be drawn onto the PDF canvas later.
                decoder.setAllocator(ImageDecoder.ALLOCATOR_SOFTWARE);
            });
        }
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        try (InputStream in = getContentResolver().openInputStream(uri)) {
            BitmapFactory.decodeStream(in, null, bounds);
        }
        int sample = 1;
        while (Math.max(bounds.outWidth, bounds.outHeight) / sample > MAX_SIDE) sample *= 2;
        BitmapFactory.Options opts = new BitmapFactory.Options();
        opts.inSampleSize = sample;
        try (InputStream in = getContentResolver().openInputStream(uri)) {
            Bitmap bmp = BitmapFactory.decodeStream(in, null, opts);
            if (bmp == null) throw new IOException("Unsupported image");
            return bmp;
        }
    }

    private void onTextRecognised(Text text) {
        List<ReportParser.OcrLine> lines = new ArrayList<>();
        for (Text.TextBlock block : text.getTextBlocks()) {
            for (Text.Line line : block.getLines()) {
                Rect box = line.getBoundingBox();
                if (box != null) lines.add(new ReportParser.OcrLine(line.getText(), box.left, box.top, box.right, box.bottom));
            }
        }
        List<String> tableRows = ReportParser.buildRows(lines);
        rawText = TextUtils.join("\n", tableRows);
        rows.clear();
        rows.addAll(ReportParser.parse(tableRows));
        showResults();
    }

    private void onScanFailed() {
        stopScanAnimation();
        progress.setVisibility(View.GONE);
        status.setText("Couldn't read this photo. Try again with better light.");
        status.setTextColor(ContextCompat.getColor(this, R.color.tint_red));
    }

    // ---------- States ----------

    private void showScanning() {
        pickPanel.setVisibility(View.GONE);
        resultsPanel.setVisibility(View.GONE);
        bottomBar.setVisibility(View.GONE);
        previewPanel.setVisibility(View.VISIBLE);
        progress.setVisibility(View.VISIBLE);
        status.setText("Reading report on your phone…");
        status.setTextColor(ContextCompat.getColor(this, R.color.mz_text_secondary));
        preview.setImageDrawable(null);
        startScanAnimation();
    }

    /** A glowing line sweeps over the photo while ML Kit reads it. */
    private void startScanAnimation() {
        scanLine.setVisibility(View.VISIBLE);
        scanGlow.setVisibility(View.VISIBLE);
        View frame = findViewById(R.id.previewFrame);
        frame.post(() -> {
            if (scanLine.getVisibility() != View.VISIBLE) return; // OCR already finished
            float travel = frame.getHeight() - scanLine.getHeight();
            scanAnim = ObjectAnimator.ofFloat(scanLine, View.TRANSLATION_Y, 0f, travel);
            scanAnim.setDuration(1300);
            scanAnim.setRepeatMode(ValueAnimator.REVERSE);
            scanAnim.setRepeatCount(ValueAnimator.INFINITE);
            scanAnim.setInterpolator(new AccelerateDecelerateInterpolator());
            scanAnim.addUpdateListener(a -> scanGlow.setTranslationY(
                    (float) a.getAnimatedValue() - scanGlow.getHeight() + scanLine.getHeight()));
            scanAnim.start();
        });
    }

    private void stopScanAnimation() {
        if (scanAnim != null) scanAnim.cancel();
        scanLine.setVisibility(View.GONE);
        scanGlow.setVisibility(View.GONE);
    }

    private void showResults() {
        stopScanAnimation();
        progress.setVisibility(View.GONE);
        status.setText(rows.isEmpty() ? "Text read, but no lab values matched"
                : rows.size() + (rows.size() == 1 ? " value found" : " values found"));
        status.setTextColor(ContextCompat.getColor(this, rows.isEmpty() ? R.color.status_pending : R.color.tint_green));

        resultsPanel.setVisibility(View.VISIBLE);
        bottomBar.setVisibility(View.VISIBLE);
        ValidationUtils.setText(tilTitle, ReportParser.guessTitle(rows));
        rawTextView.setText(rawText.isEmpty() ? "No text was found in this photo." : rawText);

        boolean empty = rows.isEmpty();
        noValuesBanner.setVisibility(empty ? View.VISIBLE : View.GONE);
        valuesHeader.setVisibility(empty ? View.GONE : View.VISIBLE);
        valuesHint.setVisibility(empty ? View.GONE : View.VISIBLE);
        valuesCard.setVisibility(empty ? View.GONE : View.VISIBLE);
        bindValues();
        save.setEnabled(photo != null);
    }

    private void bindValues() {
        valuesList.removeAllViews();
        valuesCount.setText(String.valueOf(rows.size()));
        List<View> views = new ArrayList<>();
        for (ReportParser.Row row : new ArrayList<>(rows)) {
            View v = LayoutInflater.from(this).inflate(R.layout.item_scan_value, valuesList, false);
            ((TextView) v.findViewById(R.id.tvScanParam)).setText(row.name);
            ((TextView) v.findViewById(R.id.tvScanRef)).setText(
                    "Ref " + row.range + (row.unit == null || row.unit.isEmpty() ? "" : "  ·  " + row.unit));
            EditText value = v.findViewById(R.id.etScanValue);
            value.setText(row.value);
            styleValue(value, row);
            value.addTextChangedListener(new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
                @Override public void onTextChanged(CharSequence s, int a, int b, int c) { }
                @Override public void afterTextChanged(Editable s) {
                    row.value = s.toString().trim();
                    styleValue(value, row);
                }
            });
            v.findViewById(R.id.btnScanRemove).setOnClickListener(x -> {
                rows.remove(row);
                v.animate().alpha(0f).translationX(v.getWidth() * 0.3f).setDuration(200)
                        .withEndAction(this::bindValues).start();
            });
            valuesList.addView(v);
            views.add(v);
        }
        valuesHeader.setVisibility(rows.isEmpty() ? View.GONE : View.VISIBLE);
        valuesCard.setVisibility(rows.isEmpty() ? View.GONE : View.VISIBLE);
        UiUtils.staggerIn(views.toArray(new View[0]));
    }

    /** Out-of-range values turn red as the user types, matching the PDF's * marker. */
    private void styleValue(EditText field, ReportParser.Row row) {
        boolean out = row.isOutOfRange();
        field.setTextColor(ContextCompat.getColor(this, out ? R.color.tint_red : R.color.mz_text));
        UiUtils.tintBackground(field, out ? R.color.status_cancelled_bg : R.color.mz_bg);
    }

    // ---------- Save ----------

    private void saveReport() {
        if (!ValidationUtils.required(tilTitle, "Give this report a name")) return;
        Patient patient = new PatientDBHelper(this).getById(userId());
        if (patient == null || photo == null) return;
        save.setEnabled(false);
        String title = ValidationUtils.text(tilTitle);
        String date = DateUtils.today();
        List<ReportParser.Row> clean = new ArrayList<>();
        for (ReportParser.Row r : rows) if (r.value != null && !r.value.isEmpty()) clean.add(r);

        worker.execute(() -> {
            try {
                File pdf = ReportGenerator.generateFromScan(this, patient, title, date, clean, photo, rawText);
                new LabManager(this).addReport(patient.id, "Scanned report", title, date, pdf.getAbsolutePath(),
                        Report.SOURCE_SCAN, rawText);
                new AlertsManager(this).add(SessionManager.ROLE_PATIENT, patient.id, "Paper report digitised",
                        title + " is now saved in My Reports.");
                runOnUiThread(() -> UiUtils.showSuccess(this, "Report saved",
                        title + "\n" + clean.size() + " values · original photo attached", () -> {
                            Intent i = new Intent(this, PdfViewerActivity.class);
                            i.putExtra(Constants.EXTRA_PATH, pdf.getAbsolutePath());
                            i.putExtra(Constants.EXTRA_TITLE, title);
                            startActivity(i);
                            finish();
                        }));
            } catch (Exception e) {
                runOnUiThread(() -> {
                    save.setEnabled(true);
                    snack("Couldn't save the report. Please try again.");
                });
            }
        });
    }

    @Override
    protected void onDestroy() {
        if (scanAnim != null) scanAnim.cancel();
        recognizer.close();
        worker.shutdown();
        super.onDestroy();
    }
}
