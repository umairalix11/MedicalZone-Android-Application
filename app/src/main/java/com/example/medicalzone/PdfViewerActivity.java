package com.example.medicalzone;

import android.graphics.pdf.PdfRenderer;
import android.os.Bundle;
import android.os.ParcelFileDescriptor;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

public class PdfViewerActivity extends AppCompatActivity {

    private PdfRenderer pdfRenderer;
    private ParcelFileDescriptor parcelFileDescriptor;
    private File pdfFile;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pdf_viewer);

        String pdfName = getIntent().getStringExtra("PDF_NAME");
        String reportTitle = getIntent().getStringExtra("REPORT_TITLE");
        if (pdfName == null) pdfName = "sample_report.pdf";
        if (reportTitle == null) reportTitle = "Lab Report";

        TextView tvTitle = findViewById(R.id.tvPdfTitle);
        tvTitle.setText(reportTitle);

        RecyclerView recyclerView = findViewById(R.id.recyclerViewPdfPages);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        try {
            pdfFile = copyAssetOrGeneratePdf(pdfName);
            parcelFileDescriptor = ParcelFileDescriptor.open(pdfFile, ParcelFileDescriptor.MODE_READ_ONLY);
            pdfRenderer = new PdfRenderer(parcelFileDescriptor);

            PdfPageAdapter adapter = new PdfPageAdapter(this, pdfRenderer);
            recyclerView.setAdapter(adapter);
        } catch (Exception e) {
            Toast.makeText(this, "Error opening PDF: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private File copyAssetOrGeneratePdf(String assetName) throws IOException {
        File outFile = new File(getCacheDir(), assetName);
        try (InputStream in = getAssets().open(assetName);
             FileOutputStream out = new FileOutputStream(outFile)) {
            byte[] buffer = new byte[1024];
            int read;
            while ((read = in.read(buffer)) != -1) {
                out.write(buffer, 0, read);
            }
        } catch (Exception e) {
            String minimalPdf = "%PDF-1.4\n" +
                    "1 0 obj<</Type /Catalog /Pages 2 0 R>>endobj\n" +
                    "2 0 obj<</Type /Pages /Kids [3 0 R] /Count 1>>endobj\n" +
                    "3 0 obj<</Type /Page /Parent 2 0 R /Resources 4 0 R /MediaBox [0 0 612 792] /Contents 5 0 R>>endobj\n" +
                    "4 0 obj<</Font<</F1<</Type /Font /Subtype /Type1 /BaseFont /Helvetica>>>>>>endobj\n" +
                    "5 0 obj<</Length 44>>stream\n" +
                    "BT /F1 24 Tf 100 700 Td (MedicalZone Lab Report) Tj ET\n" +
                    "endstream\n" +
                    "endobj\n" +
                    "xref\n0 6\n" +
                    "0000000000 65535 f \n" +
                    "0000000009 00000 n \n" +
                    "0000000058 00000 n \n" +
                    "0000000115 00000 n \n" +
                    "0000000215 00000 n \n" +
                    "0000000307 00000 n \n" +
                    "trailer<</Size 6 /Root 1 0 R>>\n" +
                    "startxref\n401\n%%EOF";
            try (FileOutputStream out = new FileOutputStream(outFile)) {
                out.write(minimalPdf.getBytes(StandardCharsets.UTF_8));
            }
        }
        return outFile;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        try {
            if (pdfRenderer != null) pdfRenderer.close();
            if (parcelFileDescriptor != null) parcelFileDescriptor.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
