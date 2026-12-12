package com.medicalzone.app.diagnostics;

import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.pdf.PdfRenderer;
import android.os.Bundle;
import android.os.ParcelFileDescriptor;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.medicalzone.app.BaseActivity;
import com.medicalzone.app.R;
import com.medicalzone.app.utils.Constants;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Native PDF rendering with android.graphics.pdf.PdfRenderer, one card per page. */
public class PdfViewerActivity extends BaseActivity {
    private final List<Bitmap> pages = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pdf_viewer);
        String title = getIntent().getStringExtra(Constants.EXTRA_TITLE);
        setupToolbar(title == null ? "Report" : title);

        String path = getIntent().getStringExtra(Constants.EXTRA_PATH);
        TextView indicator = findViewById(R.id.tvPageIndicator);
        try {
            renderAll(new File(path == null ? "" : path));
        } catch (IOException | RuntimeException e) {
            toast("Could not open this report");
            finish();
            return;
        }

        RecyclerView rv = findViewById(R.id.rvPages);
        LinearLayoutManager lm = new LinearLayoutManager(this);
        rv.setLayoutManager(lm);
        rv.setAdapter(new PageAdapter(pages));
        indicator.setText(String.format(Locale.US, "Page 1 of %d", pages.size()));
        rv.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override public void onScrolled(@NonNull RecyclerView r, int dx, int dy) {
                int first = Math.max(0, lm.findFirstVisibleItemPosition());
                indicator.setText(String.format(Locale.US, "Page %d of %d", first + 1, pages.size()));
            }
        });
    }

    private void renderAll(File file) throws IOException {
        ParcelFileDescriptor fd = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY);
        PdfRenderer renderer = new PdfRenderer(fd);
        try {
            // Render at screen width (capped) to keep memory use low.
            int targetWidth = Math.max(720, getResources().getDisplayMetrics().widthPixels);
            for (int i = 0; i < renderer.getPageCount(); i++) {
                PdfRenderer.Page page = renderer.openPage(i);
                int width = Math.min(targetWidth, 1600);
                int height = (int) ((float) width * page.getHeight() / page.getWidth());
                Bitmap bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
                bmp.eraseColor(Color.WHITE);
                page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY);
                page.close();
                pages.add(bmp);
            }
        } finally {
            renderer.close();
            fd.close();
        }
    }

    @Override
    protected void onDestroy() {
        for (Bitmap b : pages) b.recycle();
        pages.clear();
        super.onDestroy();
    }

    private static class PageAdapter extends RecyclerView.Adapter<PageAdapter.Holder> {
        private final List<Bitmap> pages;

        PageAdapter(List<Bitmap> pages) {
            this.pages = pages;
        }

        @NonNull
        @Override
        public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            return new Holder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_pdf_page, parent, false));
        }

        @Override
        public void onBindViewHolder(@NonNull Holder h, int position) {
            h.image.setImageBitmap(pages.get(position));
        }

        @Override
        public int getItemCount() { return pages.size(); }

        static class Holder extends RecyclerView.ViewHolder {
            final ImageView image;

            Holder(View v) {
                super(v);
                image = v.findViewById(R.id.ivPage);
            }
        }
    }
}
