package com.medicalzone.app.pharmacy;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.snackbar.Snackbar;
import com.medicalzone.app.BaseActivity;
import com.medicalzone.app.R;
import com.medicalzone.app.database.MedicineManager;
import com.medicalzone.app.models.Medicine;
import com.medicalzone.app.utils.Constants;
import com.medicalzone.app.utils.UiUtils;
import com.medicalzone.app.utils.MedicinePhotos;

/** Product page: dosage, pricing, stock and a quantity stepper. */
public class MedicineDetailsActivity extends BaseActivity {
    private MedicineManager manager;
    private Medicine medicine;
    private int quantity = 1;
    private TextView qty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_medicine_details);
        setupToolbar("");
        manager = new MedicineManager(this);
        medicine = manager.getById(getIntent().getLongExtra(Constants.EXTRA_ID, -1));
        if (medicine == null) {
            toast("Medicine not found");
            finish();
            return;
        }

        UiUtils.bindCategoryIcon(findViewById(R.id.detailIconWrap), findViewById(R.id.detailIcon), medicine.category);
        MedicinePhotos.bind(findViewById(R.id.detailPhoto), medicine, true);
        ((TextView) findViewById(R.id.tvDetailCategory)).setText(medicine.category);
        findViewById(R.id.tvDetailRx).setVisibility(medicine.requiresRx ? View.VISIBLE : View.GONE);
        ((TextView) findViewById(R.id.tvDetailName)).setText(medicine.name);
        ((TextView) findViewById(R.id.tvDetailDosage)).setText(medicine.dosage);
        ((TextView) findViewById(R.id.tvDetailPrice)).setText(UiUtils.money(medicine.price));

        TextView stock = findViewById(R.id.tvDetailStock);
        int color;
        if (medicine.isOutOfStock()) {
            stock.setText("Out of stock");
            color = R.color.tint_red;
        } else if (medicine.isLowStock()) {
            stock.setText("Only " + medicine.stock + " left");
            color = R.color.tint_amber;
        } else {
            stock.setText(medicine.stock + " in stock");
            color = R.color.tint_green;
        }
        stock.setTextColor(ContextCompat.getColor(this, color));

        info(R.id.rowMaker, R.drawable.ic_hospital, "Manufacturer", medicine.manufacturer);
        info(R.id.rowUsage, R.drawable.ic_info, "How to use", medicine.description);

        View stepper = findViewById(R.id.stepper);
        qty = stepper.findViewById(R.id.tvQty);
        stepper.findViewById(R.id.btnMinus).setOnClickListener(v -> setQuantity(quantity - 1));
        stepper.findViewById(R.id.btnPlus).setOnClickListener(v -> setQuantity(quantity + 1));

        MaterialButton add = findViewById(R.id.btnAddToCart);
        add.setEnabled(!medicine.isOutOfStock());
        if (medicine.isOutOfStock()) add.setText("Out of stock");
        add.setOnClickListener(v -> {
            if (manager.addToCart(userId(), medicine.id, quantity)) {
                Snackbar.make(v, quantity + " × " + medicine.name + " added", Snackbar.LENGTH_LONG)
                        .setAction("View cart", x -> startActivity(new Intent(this, CartActivity.class)))
                        .setAnchorView(v)
                        .show();
            } else {
                int inCart = manager.getQuantityInCart(userId(), medicine.id);
                snack("You already have " + inCart + " in your cart. Only " + medicine.stock + " available.");
            }
        });
        setQuantity(1);
    }

    private void setQuantity(int q) {
        int max = Math.max(1, medicine.stock);
        quantity = Math.max(1, Math.min(q, max));
        qty.setText(String.valueOf(quantity));
        UiUtils.pop(qty);
    }

    private void info(int rowId, int icon, String label, String value) {
        View row = findViewById(rowId);
        ((ImageView) row.findViewById(R.id.infoIcon)).setImageResource(icon);
        ((TextView) row.findViewById(R.id.infoLabel)).setText(label);
        ((TextView) row.findViewById(R.id.infoValue)).setText(value);
    }
}
