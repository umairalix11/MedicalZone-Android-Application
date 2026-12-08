package com.example.medicalzone;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.pdf.PdfRenderer;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

public class PdfPageAdapter extends RecyclerView.Adapter<PdfPageAdapter.ViewHolder> {

    private final Context context;
    private final PdfRenderer pdfRenderer;

    public PdfPageAdapter(Context context, PdfRenderer pdfRenderer) {
        this.context = context;
        this.pdfRenderer = pdfRenderer;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_pdf_page, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        if (pdfRenderer == null) return;

        try {
            PdfRenderer.Page page = pdfRenderer.openPage(position);
            int width = context.getResources().getDisplayMetrics().widthPixels;
            int height = (int) (width * ((float) page.getHeight() / page.getWidth()));

            Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
            page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY);
            holder.ivPdfPage.setImageBitmap(bitmap);
            page.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public int getItemCount() {
        return pdfRenderer != null ? pdfRenderer.getPageCount() : 0;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivPdfPage;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivPdfPage = itemView.findViewById(R.id.ivPdfPage);
        }
    }
}
