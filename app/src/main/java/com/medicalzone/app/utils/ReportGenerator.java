package com.medicalzone.app.utils;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.pdf.PdfDocument;

import com.medicalzone.app.models.LabTest;
import com.medicalzone.app.models.Patient;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Renders A4 laboratory reports with android.graphics.pdf.PdfDocument.
 * <ul>
 *   <li>{@link #generate}: a lab test booked in the app (demo results).</li>
 *   <li>{@link #generateFromScan}: a digitised paper report. Page 1 is the clean results
 *       table read by OCR, page 2 is the original photo for reference.</li>
 * </ul>
 */
public final class ReportGenerator {
    private static final int W = 595;
    private static final int H = 842;
    private static final int M = 40;
    private static final int MAX_ROWS = 16;

    private static final int TEAL = Color.parseColor("#0F766E");
    private static final int DARK = Color.parseColor("#0F172A");
    private static final int GREY = Color.parseColor("#64748B");
    private static final int LINE = Color.parseColor("#E2E8F0");
    private static final int RED = Color.parseColor("#B91C1C");
    private static final Typeface BOLD = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD);
    private static final Typeface REGULAR = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL);

    private ReportGenerator() { }

    /** Report for a test booked through the app. */
    public static File generate(Context context, Patient patient, LabTest test, String date) throws IOException {
        List<String[]> rows = new ArrayList<>();
        if (test.parameters != null) {
            for (String row : test.parameters.split(";")) {
                String[] p = row.split("\\|");
                if (p.length >= 4) rows.add(new String[]{p[0], p[1], p[2], p[3]});
            }
        }
        PdfDocument doc = new PdfDocument();
        PdfDocument.Page page = doc.startPage(new PdfDocument.PageInfo.Builder(W, H, 1).create());
        drawResultsPage(page.getCanvas(), patient, test.name, test.category + " · Method: automated analyser",
                date, rows, false, null);
        doc.finishPage(page);
        return write(context, doc);
    }

    /** Digitised paper report: OCR results table plus the original photo. */
    public static File generateFromScan(Context context, Patient patient, String title, String date,
                                        List<ReportParser.Row> values, Bitmap photo, String rawText) throws IOException {
        List<String[]> rows = new ArrayList<>();
        for (ReportParser.Row r : values) {
            rows.add(new String[]{r.name, r.value, r.unit == null || r.unit.isEmpty() ? "-" : r.unit, r.range});
        }
        PdfDocument doc = new PdfDocument();
        PdfDocument.Page first = doc.startPage(new PdfDocument.PageInfo.Builder(W, H, 1).create());
        drawResultsPage(first.getCanvas(), patient, title, "Digitised from a paper report with on-device OCR",
                date, rows, true, rawText);
        doc.finishPage(first);

        if (photo != null) {
            PdfDocument.Page second = doc.startPage(new PdfDocument.PageInfo.Builder(W, H, 2).create());
            drawPhotoPage(second.getCanvas(), photo);
            doc.finishPage(second);
        }
        return write(context, doc);
    }

    private static void drawResultsPage(Canvas c, Patient patient, String title, String subtitle, String date,
                                        List<String[]> rows, boolean scanned, String rawText) {
        Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
        Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
        Paint rule = new Paint();
        rule.setColor(LINE);
        rule.setStrokeWidth(1f);

        drawHeader(c, fill, text, scanned ? "Digitised Report" : "Digital Laboratory Report", date);

        // Patient block
        fill.setColor(Color.parseColor("#F0FDFA"));
        c.drawRoundRect(new RectF(M, 136, W - M, 222), 12, 12, fill);
        field(c, text, "PATIENT", safe(patient.name), M + 16, 160);
        field(c, text, "AGE / GENDER", (patient.age > 0 ? patient.age + " yrs" : "-") + " / " + safe(patient.gender), M + 200, 160);
        field(c, text, "BLOOD GROUP", safe(patient.bloodGroup), M + 380, 160);
        field(c, text, scanned ? "DIGITISED ON" : "SAMPLE COLLECTED",
                DateUtils.pretty(date) + (scanned ? "" : ", 09:15 AM"), M + 16, 200);
        field(c, text, "PATIENT ID", "PT-" + String.format(Locale.US, "%05d", patient.id), M + 200, 200);
        field(c, text, "STATUS", scanned ? "Scanned copy" : "Final", M + 380, 200);

        // Title
        text.setColor(DARK);
        text.setTypeface(BOLD);
        text.setTextSize(17);
        c.drawText(title, M, 262, text);
        text.setTypeface(REGULAR);
        text.setTextSize(10);
        text.setColor(GREY);
        c.drawText(subtitle, M, 278, text);

        // Table
        int y = 298;
        fill.setColor(LINE);
        c.drawRoundRect(new RectF(M, y, W - M, y + 26), 6, 6, fill);
        text.setColor(DARK);
        text.setTypeface(BOLD);
        text.setTextSize(10);
        int cParam = M + 12, cResult = M + 230, cUnit = M + 320, cRef = M + 400;
        c.drawText("PARAMETER", cParam, y + 17, text);
        c.drawText("RESULT", cResult, y + 17, text);
        c.drawText("UNIT", cUnit, y + 17, text);
        c.drawText("REFERENCE RANGE", cRef, y + 17, text);
        y += 26;

        int abnormal = 0;
        int shown = Math.min(rows.size(), MAX_ROWS);
        for (int i = 0; i < shown; i++) {
            String[] p = rows.get(i);
            boolean out = ReportParser.isOutOfRange(p[1], p[3]);
            if (out) abnormal++;
            text.setTypeface(REGULAR);
            text.setTextSize(11);
            text.setColor(DARK);
            c.drawText(p[0], cParam, y + 20, text);
            text.setTypeface(BOLD);
            text.setColor(out ? RED : DARK);
            c.drawText(p[1] + (out ? "  *" : ""), cResult, y + 20, text);
            text.setTypeface(REGULAR);
            text.setColor(GREY);
            c.drawText(p[2], cUnit, y + 20, text);
            c.drawText(p[3], cRef, y + 20, text);
            c.drawLine(M, y + 30, W - M, y + 30, rule);
            y += 30;
        }
        if (rows.isEmpty()) {
            text.setColor(GREY);
            text.setTextSize(11);
            c.drawText("No lab values were recognised. The original scan is attached on the next page.", cParam, y + 22, text);
            y += 34;
        }

        // Interpretation
        y += 24;
        text.setColor(DARK);
        text.setTypeface(BOLD);
        text.setTextSize(12);
        c.drawText("Interpretation", M, y, text);
        text.setTypeface(REGULAR);
        text.setTextSize(11);
        text.setColor(GREY);
        String note;
        if (rows.isEmpty()) note = "Please read the original report on page 2.";
        else if (abnormal == 0) note = "All recognised parameters are within the reference range.";
        else note = abnormal + " parameter(s) marked * are outside the reference range. Please consult your doctor.";
        c.drawText(note, M, y + 18, text);

        // Raw OCR text excerpt for scans with nothing parsed
        if (scanned && rows.isEmpty() && rawText != null && !rawText.isEmpty()) {
            text.setTextSize(9);
            int ty = y + 46;
            for (String line : rawText.split("\n")) {
                if (ty > H - 140) break;
                c.drawText(line.length() > 95 ? line.substring(0, 95) + "…" : line, M, ty, text);
                ty += 13;
            }
        }

        // Signature
        text.setTextSize(11);
        text.setColor(DARK);
        text.setTypeface(BOLD);
        c.drawText(scanned ? "Digitised by MedicalZone" : "Dr. Saima Qureshi, FCPS (Pathology)", M, H - 110, text);
        text.setTypeface(REGULAR);
        text.setColor(GREY);
        c.drawText(scanned ? "Read with Google ML Kit text recognition on this device. Check values against the original."
                : "Consultant Pathologist · Electronically verified", M, H - 94, text);

        // Footer
        c.drawLine(M, H - 64, W - M, H - 64, rule);
        text.setTextSize(9);
        c.drawText("Generated by MedicalZone for academic demonstration. Not valid for clinical decisions.", M, H - 46, text);
    }

    private static void drawPhotoPage(Canvas c, Bitmap photo) {
        Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
        text.setColor(DARK);
        text.setTypeface(BOLD);
        text.setTextSize(14);
        c.drawText("Original scan", M, M + 14, text);

        int top = M + 30;
        int maxW = W - 2 * M;
        int maxH = H - top - M;
        float scale = Math.min((float) maxW / photo.getWidth(), (float) maxH / photo.getHeight());
        int w = Math.round(photo.getWidth() * scale);
        int h = Math.round(photo.getHeight() * scale);
        int left = (W - w) / 2;
        Paint img = new Paint(Paint.FILTER_BITMAP_FLAG | Paint.ANTI_ALIAS_FLAG);
        c.drawBitmap(photo, null, new Rect(left, top, left + w, top + h), img);
        Paint border = new Paint(Paint.ANTI_ALIAS_FLAG);
        border.setStyle(Paint.Style.STROKE);
        border.setColor(LINE);
        border.setStrokeWidth(1f);
        c.drawRect(left, top, left + w, top + h, border);
    }

    private static void drawHeader(Canvas c, Paint fill, Paint text, String subtitle, String date) {
        fill.setColor(TEAL);
        c.drawRect(0, 0, W, 112, fill);
        fill.setColor(Color.WHITE);
        c.drawRoundRect(new RectF(M, 34, M + 40, 74), 10, 10, fill);
        fill.setColor(TEAL);
        c.drawRect(M + 17, 42, M + 23, 66, fill);
        c.drawRect(M + 8, 51, M + 32, 57, fill);

        text.setColor(Color.WHITE);
        text.setTypeface(BOLD);
        text.setTextSize(20);
        c.drawText("MedicalZone Diagnostics", M + 54, 56, text);
        text.setTypeface(REGULAR);
        text.setTextSize(10);
        text.setColor(Color.parseColor("#CCFBF1"));
        c.drawText(subtitle + "  ·  Kahuta, Pakistan", M + 54, 72, text);

        String reportNo = "MZ-" + (System.currentTimeMillis() % 1000000);
        text.setTextAlign(Paint.Align.RIGHT);
        text.setColor(Color.WHITE);
        text.setTypeface(BOLD);
        text.setTextSize(11);
        c.drawText("Report " + reportNo, W - M, 56, text);
        text.setTypeface(REGULAR);
        text.setColor(Color.parseColor("#CCFBF1"));
        c.drawText(DateUtils.prettyLong(date), W - M, 72, text);
        text.setTextAlign(Paint.Align.LEFT);
    }

    private static void field(Canvas c, Paint p, String label, String value, int x, int y) {
        p.setTextSize(8.5f);
        p.setColor(GREY);
        p.setTypeface(BOLD);
        c.drawText(label, x, y, p);
        p.setTextSize(12);
        p.setColor(DARK);
        p.setTypeface(REGULAR);
        c.drawText(value, x, y + 15, p);
    }

    private static File write(Context context, PdfDocument doc) throws IOException {
        File dir = new File(context.getFilesDir(), "reports");
        if (!dir.exists() && !dir.mkdirs()) throw new IOException("Cannot create reports folder");
        File file = new File(dir, "report_" + System.currentTimeMillis() + ".pdf");
        FileOutputStream out = new FileOutputStream(file);
        try {
            doc.writeTo(out);
        } finally {
            out.close();
            doc.close();
        }
        return file;
    }

    private static String safe(String s) {
        return s == null || s.isEmpty() ? "-" : s;
    }
}
