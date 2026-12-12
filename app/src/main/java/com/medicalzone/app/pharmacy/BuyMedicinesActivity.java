package com.medicalzone.app.pharmacy;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.medicalzone.app.BaseActivity;
import com.medicalzone.app.R;
import com.medicalzone.app.adapters.MedicineAdapter;
import com.medicalzone.app.database.MedicineManager;
import com.medicalzone.app.models.Medicine;
import com.medicalzone.app.utils.Constants;
import com.medicalzone.app.utils.UiUtils;

import java.util.List;

/** Searchable medicine catalogue with category chips and a live cart badge. */
public class BuyMedicinesActivity extends BaseActivity {
    private MedicineManager manager;
    private MedicineAdapter adapter;
    private RecyclerView recycler;
    private TextView badge;
    private ExtendedFloatingActionButton fab;
    private String category = "All";
    private String query = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_buy_medicines);
        setupToolbar("Pharmacy");
        manager = new MedicineManager(this);

        badge = findViewById(R.id.tvCartBadge);
        fab = findViewById(R.id.fabCart);
        findViewById(R.id.cartAction).setOnClickListener(v -> openCart());
        fab.setOnClickListener(v -> openCart());

        recycler = findViewById(R.id.recycler);
        recycler.setPadding(UiUtils.dp(this, 14), 0, UiUtils.dp(this, 14), UiUtils.dp(this, 96));
        recycler.setLayoutManager(new GridLayoutManager(this, 2));
        adapter = new MedicineAdapter(new MedicineAdapter.Listener() {
            @Override public void onOpen(Medicine m) {
                Intent i = new Intent(BuyMedicinesActivity.this, MedicineDetailsActivity.class);
                i.putExtra(Constants.EXTRA_ID, m.id);
                startActivity(i);
            }
            @Override public void onAdd(Medicine m, View source) {
                if (manager.addToCart(userId(), m.id, 1)) {
                    UiUtils.pop(source);
                    updateCart(true);
                } else {
                    snack("Only " + m.stock + " in stock, all already in your cart");
                }
            }
        });
        recycler.setAdapter(adapter);
        UiUtils.setupEmpty(findViewById(R.id.emptyState), R.drawable.ic_pharmacy, "No medicines found",
                "Check the spelling or try another category.");

        ChipGroup chips = findViewById(R.id.chipCategory);
        addChip(chips, "All");
        for (String c : Constants.MEDICINE_CATEGORIES) addChip(chips, c);
        chips.setOnCheckedStateChangeListener((g, ids) -> {
            if (ids.isEmpty()) return;
            category = (String) g.findViewById(ids.get(0)).getTag();
            refresh();
        });

        EditText search = findViewById(R.id.tilMedicineSearchInput);
        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void afterTextChanged(Editable s) {
                query = s.toString();
                refresh();
            }
        });
        if (getIntent().hasExtra(Constants.EXTRA_QUERY)) search.requestFocus();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refresh();
        updateCart(false);
    }

    private void addChip(ChipGroup group, String label) {
        Chip chip = (Chip) LayoutInflater.from(this).inflate(R.layout.item_chip_filter, group, false);
        chip.setId(View.generateViewId());
        chip.setText(label);
        chip.setTag(label);
        group.addView(chip);
        if (label.equals(category)) chip.setChecked(true);
    }

    private void refresh() {
        List<Medicine> list = manager.getMedicines(category, query);
        adapter.submit(list);
        UiUtils.toggleEmpty(findViewById(R.id.emptyState), recycler, list.isEmpty());
    }

    private void updateCart(boolean animate) {
        int count = manager.getCartCount(userId());
        badge.setVisibility(count > 0 ? View.VISIBLE : View.GONE);
        badge.setText(count > 99 ? "99+" : String.valueOf(count));
        if (count > 0) {
            fab.setText("View cart · " + count);
            if (fab.getVisibility() != View.VISIBLE) {
                fab.setVisibility(View.VISIBLE);
                UiUtils.pop(fab);
            }
        } else {
            fab.setVisibility(View.GONE);
        }
        if (animate) UiUtils.pop(badge);
    }

    private void openCart() {
        startActivity(new Intent(this, CartActivity.class));
    }
}
