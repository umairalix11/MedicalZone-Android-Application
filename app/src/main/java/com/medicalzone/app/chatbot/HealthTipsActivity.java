package com.medicalzone.app.chatbot;

import android.app.Activity;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.medicalzone.app.BaseActivity;
import com.medicalzone.app.R;
import com.medicalzone.app.adapters.HealthTipAdapter;
import com.medicalzone.app.models.HealthTip;
import com.medicalzone.app.utils.HealthTipsRepository;
import com.medicalzone.app.utils.UiUtils;

import java.util.ArrayList;
import java.util.List;

/** Curated preventive-care feed filtered by topic. */
public class HealthTipsActivity extends BaseActivity {
    private HealthTipAdapter adapter;
    private final List<HealthTip> all = HealthTipsRepository.getAll();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search_list);
        setupToolbar("Wellness tips");
        findViewById(R.id.tilSearch).setVisibility(View.GONE);
        findViewById(R.id.filterScroll).setVisibility(View.VISIBLE);
        ((TextView) findViewById(R.id.tvListCaption)).setText("Short reads from our doctors");

        RecyclerView rv = findViewById(R.id.recycler);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new HealthTipAdapter(false, tip -> showTip(this, tip));
        rv.setAdapter(adapter);

        ChipGroup chips = findViewById(R.id.chipFilter);
        for (String c : HealthTipsRepository.CATEGORIES) {
            Chip chip = (Chip) LayoutInflater.from(this).inflate(R.layout.item_chip_filter, chips, false);
            chip.setId(View.generateViewId());
            chip.setText(c);
            chip.setTag(c);
            chips.addView(chip);
        }
        chips.setOnCheckedStateChangeListener((g, ids) -> {
            if (ids.isEmpty()) return;
            filter((String) g.findViewById(ids.get(0)).getTag());
        });
        ((Chip) chips.getChildAt(0)).setChecked(true);
    }

    private void filter(String category) {
        List<HealthTip> list = new ArrayList<>();
        for (HealthTip t : all) if ("All".equals(category) || t.category.equals(category)) list.add(t);
        adapter.submit(list);
    }

    /** Opens an article in a bottom sheet; shared with the home carousel. */
    public static void showTip(Activity activity, HealthTip tip) {
        BottomSheetDialog sheet = new BottomSheetDialog(activity);
        View v = LayoutInflater.from(activity).inflate(R.layout.sheet_health_tip, null, false);
        ImageView icon = v.findViewById(R.id.sheetTipIcon);
        icon.setImageResource(tip.iconRes);
        UiUtils.tintIcon(icon, tip.tintColor);
        UiUtils.tintBackground(v.findViewById(R.id.sheetTipIconWrap), tip.bgColor);
        TextView cat = v.findViewById(R.id.sheetTipCategory);
        cat.setText(tip.category + " · " + tip.readMinutes + " min read");
        cat.setTextColor(ContextCompat.getColor(activity, tip.tintColor));
        ((TextView) v.findViewById(R.id.sheetTipTitle)).setText(tip.title);
        ((TextView) v.findViewById(R.id.sheetTipContent)).setText(tip.content);
        sheet.setContentView(v);
        sheet.getBehavior().setState(BottomSheetBehavior.STATE_EXPANDED);
        sheet.show();
    }
}
