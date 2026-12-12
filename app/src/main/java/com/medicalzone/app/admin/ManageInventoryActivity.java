package com.medicalzone.app.admin;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.medicalzone.app.BaseActivity;
import com.medicalzone.app.R;
import com.medicalzone.app.adapters.InventoryAdapter;
import com.medicalzone.app.database.InventoryManager;
import com.medicalzone.app.models.Medicine;
import com.medicalzone.app.utils.Constants;
import com.medicalzone.app.utils.UiUtils;

import java.util.List;

/** Pharmacy stock control: browse, filter low stock, add and edit medicines. */
public class ManageInventoryActivity extends BaseActivity {
    private InventoryManager inventory;
    private InventoryAdapter adapter;
    private RecyclerView recycler;
    private TextView caption;
    private String query = "";
    private boolean lowOnly;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search_list);
        setupToolbar("Inventory");
        inventory = new InventoryManager(this);
        caption = findViewById(R.id.tvListCaption);

        recycler = findViewById(R.id.recycler);
        recycler.setLayoutManager(new LinearLayoutManager(this));
        adapter = new InventoryAdapter(m -> {
            Intent i = new Intent(this, UpdateMedicineActivity.class);
            i.putExtra(Constants.EXTRA_ID, m.id);
            startActivity(i);
        });
        recycler.setAdapter(adapter);
        UiUtils.setupEmpty(findViewById(R.id.emptyState), R.drawable.ic_inventory, "Nothing to show",
                "Try a different search or add a new medicine.");

        findViewById(R.id.filterScroll).setVisibility(View.VISIBLE);
        ChipGroup chips = findViewById(R.id.chipFilter);
        for (String label : new String[]{"All stock", "Low stock"}) {
            Chip chip = (Chip) LayoutInflater.from(this).inflate(R.layout.item_chip_filter, chips, false);
            chip.setId(View.generateViewId());
            chip.setText(label);
            chip.setTag(label);
            chips.addView(chip);
        }
        chips.setOnCheckedStateChangeListener((g, ids) -> {
            if (ids.isEmpty()) return;
            lowOnly = "Low stock".equals(g.findViewById(ids.get(0)).getTag());
            refresh();
        });
        ((Chip) chips.getChildAt(0)).setChecked(true);

        EditText search = findViewById(R.id.tilSearchInput);
        search.setHint("Search medicines");
        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void afterTextChanged(Editable s) {
                query = s.toString();
                refresh();
            }
        });

        ExtendedFloatingActionButton fab = findViewById(R.id.fabAdd);
        fab.setText("Add medicine");
        fab.setVisibility(View.VISIBLE);
        fab.setOnClickListener(v -> startActivity(new Intent(this, AddInventoryActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        refresh();
    }

    private void refresh() {
        List<Medicine> list = inventory.getAll(query, lowOnly);
        adapter.submit(list);
        int units = 0;
        for (Medicine m : list) units += m.stock;
        caption.setText(list.size() + " products · " + units + " units in stock");
        UiUtils.toggleEmpty(findViewById(R.id.emptyState), recycler, list.isEmpty());
    }
}
