package com.medicalzone.app.pharmacy;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.android.material.textfield.TextInputLayout;
import com.medicalzone.app.BaseActivity;
import com.medicalzone.app.R;
import com.medicalzone.app.adapters.CartAdapter;
import com.medicalzone.app.database.AlertsManager;
import com.medicalzone.app.database.MedicineManager;
import com.medicalzone.app.database.PatientDBHelper;
import com.medicalzone.app.models.CartItem;
import com.medicalzone.app.models.Patient;
import com.medicalzone.app.utils.Constants;
import com.medicalzone.app.utils.SessionManager;
import com.medicalzone.app.utils.UiUtils;
import com.medicalzone.app.utils.ValidationUtils;

import java.util.List;
import java.util.Locale;

/** Cart with live bill summary, free-delivery progress and cash-on-delivery checkout. */
public class CartActivity extends BaseActivity {
    private MedicineManager manager;
    private CartAdapter adapter;
    private TextView subtotal, delivery, total, barTotal, freeDelivery;
    private LinearProgressIndicator progress;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);
        setupToolbar("Your cart");
        manager = new MedicineManager(this);

        subtotal = findViewById(R.id.tvSubtotal);
        delivery = findViewById(R.id.tvDelivery);
        total = findViewById(R.id.tvTotal);
        barTotal = findViewById(R.id.tvBarTotal);
        freeDelivery = findViewById(R.id.tvFreeDelivery);
        progress = findViewById(R.id.progressFreeDelivery);

        RecyclerView rv = findViewById(R.id.recycler);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new CartAdapter(new CartAdapter.Listener() {
            @Override public void onQuantity(CartItem item, int q) {
                manager.updateCartQuantity(item.id, q);
                refresh();
            }
            @Override public void onRemove(CartItem item) {
                manager.removeFromCart(item.id);
                snack(item.name + " removed");
                refresh();
            }
        });
        rv.setAdapter(adapter);
        UiUtils.setupEmpty(findViewById(R.id.emptyState), R.drawable.ic_cart, "Your cart is empty",
                "Add medicines from the pharmacy and they'll wait for you here.");
        findViewById(R.id.btnCheckout).setOnClickListener(v -> askAddress());
        refresh();
    }

    private void refresh() {
        List<CartItem> items = manager.getCart(userId());
        adapter.submit(items);
        boolean empty = items.isEmpty();
        UiUtils.toggleEmpty(findViewById(R.id.emptyState), findViewById(R.id.cartContent), empty);
        findViewById(R.id.checkoutBar).setVisibility(empty ? View.GONE : View.VISIBLE);
        if (empty) return;

        double sub = 0;
        for (CartItem i : items) sub += i.subtotal();
        double fee = MedicineManager.deliveryFee(sub);
        subtotal.setText(UiUtils.money(sub));
        delivery.setText(fee == 0 ? "Free" : UiUtils.money(fee));
        total.setText(UiUtils.money(sub + fee));
        barTotal.setText(UiUtils.money(sub + fee));

        int pct = (int) Math.min(100, Math.round(sub * 100 / Constants.FREE_DELIVERY_ABOVE));
        progress.setProgressCompat(pct, true);
        if (fee == 0) {
            freeDelivery.setText("You've unlocked free delivery");
        } else {
            freeDelivery.setText(String.format(Locale.US, "Add %s more for free delivery",
                    UiUtils.money(Constants.FREE_DELIVERY_ABOVE - sub)));
        }
    }

    private void askAddress() {
        Patient p = new PatientDBHelper(this).getById(userId());
        View v = LayoutInflater.from(this).inflate(R.layout.dialog_checkout, null, false);
        TextInputLayout til = v.findViewById(R.id.tilCheckoutAddress);
        if (p != null) ValidationUtils.setText(til, p.address);
        androidx.appcompat.app.AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle("Confirm delivery")
                .setView(v)
                .setNegativeButton("Back", null)
                .setPositiveButton("Place order", null)
                .create();
        dialog.setOnShowListener(d -> dialog.getButton(androidx.appcompat.app.AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(x -> {
                    if (!ValidationUtils.required(til, "Enter a delivery address")) return;
                    dialog.dismiss();
                    placeOrder(ValidationUtils.text(til));
                }));
        dialog.show();
    }

    private void placeOrder(String address) {
        long result = manager.checkout(userId(), address);
        if (result == MedicineManager.CHECKOUT_OUT_OF_STOCK) {
            snack("Some items just went out of stock. Please review your cart.");
            refresh();
            return;
        }
        if (result < 0) {
            refresh();
            return;
        }
        String orderNo = String.format(Locale.US, "#MZ%04d", result);
        new AlertsManager(this).add(SessionManager.ROLE_PATIENT, userId(), "Order placed " + orderNo,
                "Your medicines are being packed. Pay cash on delivery.");
        UiUtils.showSuccess(this, "Order placed", "Order " + orderNo + " will reach you soon.\nPay cash on delivery.",
                () -> {
                    startActivity(new Intent(this, OrdersActivity.class));
                    finish();
                });
    }
}
