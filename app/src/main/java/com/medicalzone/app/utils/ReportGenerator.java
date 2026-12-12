package com.medicalzone.app.utils;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.pdf.PdfDocument;

import com.medicalzone.app.models.LabTest;
import com.medicalzone.app.models.Patient;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

/** Renders a one-page A4 laboratory report with android.graphics.pdf.PdfDocument. */
public final class ReportGenerator {
    private static final int W = 595;
    private static final int H = 842;
    private static final int M = 40;

    private ReportGenerator() { }

    public static File generate(Context context, Patient patient, LabTest test, String date) throws IOException {
        PdfDocument doc = new PdfDocument();
        PdfDocument.PageInfo info = new PdfDocument.PageInfo.Builder(W, H, 1).create();
        PdfDocument.Page page = doc.startPage(info);
        Canvas c = page.getCanvas();

        int teal = Color.parseColor("#0F766E");
        int dark = Color.parseColor("#0F172A");
        int grey = Color.parseColor("#64748B");
        int line = Color.parseColor("#E2E8F0");
        int red = Color.parseColor("#B91C1C");

        Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
        Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
        Typeface bold = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD);
        Typeface regular = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL);

        // Header band
        fill.setColor(teal);
        c.drawRect(0, 0, W, 112, fill);
        fill.setColor(Color.WHITE);
        c.drawRoundRect(new RectF(M, 34, M + 40, 74), 10, 10, fill);
        fill.setColor(teal);
        c.drawRect(M + 17, 42, M + 23, 66, fill);
        fill.setColor(teal);
        c.drawRect(M + 8, 51, M + 32, 57, fill);

        text.setColor(Color.WHITE);
        text.setTypeface(bold);
        text.setTextSize(20);
        c.drawText("MedicalZone Diagnostics", M + 54, 56, text);
        text.setTypeface(regular);
        text.setTextSize(10);
        text.setColor(Color.parseColor("#CCFBF1"));
        c.drawText("Digital Laboratory Report  ·  Kahuta, Pakistan", M + 54, 72, text);

        String reportNo = "MZ-" + (System.currentTimeMillis() % 1000000);
        text.setTextAlign(Paint.Align.RIGHT);
        text.setColor(Color.WHITE);
        text.setTypeface(bold);
        text.setTextSize(11);
        c.drawText("Report " + reportNo, W - M, 56, text);
        text.setTypeface(regular);
        text.setColor(Color.parseColor("#CCFBF1"));
        c.drawText(DateUtils.prettyLong(date), W - M, 72, text);
        text.setTextAlign(Paint.Align.LEFT);

        // Patient block
        fill.setColor(Color.parseColor("#F0FDFA"));
        c.drawRoundRect(new RectF(M, 136, W - M, 222), 12, 12, fill);
        drawField(c, text, "PATIENT", safe(patient.name), M + 16, 160, grey, dark, bold, regular);
        drawField(c, text, "AGE / GENDER", (patient.age > 0 ? patient.age + " yrs" : "-") + " / " + safe(patient.gender),
                M + 200, 160, grey, dark, bold, regular);
        drawField(c, text, "BLOOD GROUP", safe(patient.bloodGroup), M + 380, 160, grey, dark, bold, regular);
        drawField(c, text, "SAMPLE COLLECTED", DateUtils.pretty(date) + ", 09:15 AM", M + 16, 200, grey, dark, bold, regular);
        drawField(c, text, "PATIENT ID", "PT-" + String.format(java.util.Locale.US, "%05d", patient.id),
                M + 200, 200, grey, dark, bold, regular);
        drawField(c, text, "STATUS", "Final", M + 380, 200, grey, dark, bold, regular);

        // Test title
        text.setColor(dark);
        text.setTypeface(bold);
        text.setTextSize(17);
        c.drawText(test.name, M, 262, text);
        text.setTypeface(regular);
        text.setTextSize(10);
        text.setColor(grey);
        c.drawText(safe(test.category) + " · Method: automated analyser", M, 278, text);

        // Table header
        int y = 298;
        fill.setColor(line);
        c.drawRoundRect(new RectF(M, y, W - M, y + 26), 6, 6, fill);
        text.setColor(dark);
        text.setTypeface(bold);
        text.setTextSize(10);
        int cParam = M + 12, cResult = M + 230, cUnit = M + 320, cRef = M + 400;
        c.drawText("PARAMETER", cParam, y + 17, text);
        c.drawText("RESULT", cResult, y + 17, text);
        c.drawText("UNIT", cUnit, y + 17, text);
        c.drawText("REFERENCE RANGE", cRef, y + 17, text);
        y += 26;

        String[] rows = test.parameters == null ? new String[0] : test.parameters.split(";");
        Paint rule = new Paint();
        rule.setColor(line);
        rule.setStrokeWidth(1f);
        int abnormal = 0;
        for (String row : rows) {
            String[] p = row.split("\\|");
            if (p.length < 4) continue;
            boolean out = isOutOfRange(p[1], p[3]);
            if (out) abnormal++;
            text.setTypeface(regular);
            text.setTextSize(11);
            text.setColor(dark);
            c.drawText(p[0], cParam, y + 20, text);
            text.setTypeface(bold);
            text.setColor(out ? red : dark);
            c.drawText(p[1] + (out ? "  *" : ""), cResult, y + 20, text);
            text.setTypeface(regular);
            text.setColor(grey);
            c.drawText(p[2], cUnit, y + 20, text);
            c.drawText(p[3], cRef, y + 20, text);
            c.drawLine(M, y + 30, W - M, y + 30, rule);
            y += 30;
        }

        // Interpretation
        y += 24;
        text.setColor(dark);
        text.setTypeface(bold);
        text.setTextSize(12);
        c.drawText("Interpretation", M, y, text);
        text.setTypeface(regular);
        text.setTextSize(11);
        text.setColor(grey);
        c.drawText(abnormal == 0
                ? "All parameters are within the reference range."
                : abnormal + " parameter(s) marked * are outside the reference range. Please consult your doctor.",
                M, y + 18, text);

        // Signature
        text.setColor(dark);
        text.setTypeface(bold);
        c.drawText("Dr. Saima Qureshi, FCPS (Pathology)", M, H - 110, text);
        text.setTypeface(regular);
        text.setColor(grey);
        c.drawText("Consultant Pathologist · Electronically verified", M, H - 94, text);

        // Footer
        c.drawLine(M, H - 64, W - M, H - 64, rule);
        text.setTextSize(9);
        c.drawText("Generated by MedicalZone for academic demonstration. Not valid for clinical decisions.", M, H - 46, text);

        doc.finishPage(page);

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

    private static void drawField(Canvas c, Paint p, String label, String value, int x, int y,
                                  int grey, int dark, Typeface bold, Typeface regular) {
        p.setTextSize(8.5f);
        p.setColor(grey);
        p.setTypeface(bold);
        c.drawText(label, x, y, p);
        p.setTextSize(12);
        p.setColor(dark);
        p.setTypeface(regular);
        c.drawText(value, x, y + 15, p);
    }

    private static boolean isOutOfRange(String value, String range) {
        try {
            double v = Double.parseDouble(value.trim());
            String r = range.trim();
            if (r.startsWith("<")) return v >= Double.parseDouble(r.substring(1).trim());
            if (r.startsWith(">")) return v <= Double.parseDouble(r.substring(1).trim());
            String[] parts = r.split("-");
            if (parts.length == 2) {
                double lo = Double.parseDouble(parts[0].trim());
                double hi = Double.parseDouble(parts[1].trim());
                return v < lo || v > hi;
            }
        } catch (Exception ignored) {
            // Non-numeric results (e.g. "Negative") are treated as normal.
        }
        return false;
    }

    private static String safe(String s) {
        return s == null || s.isEmpty() ? "-" : s;
    }
}
