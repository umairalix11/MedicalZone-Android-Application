package com.medicalzone.app.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.medicalzone.app.R;
import com.medicalzone.app.models.CartItem;
import com.medicalzone.app.utils.UiUtils;

import java.util.ArrayList;
import java.util.List;

/** Cart rows with a quantity stepper capped at available stock. */
public class CartAdapter extends RecyclerView.Adapter<CartAdapter.Holder> {
    public interface Listener {
        void onQuantity(CartItem item, int quantity);
        void onRemove(CartItem item);
    }

    private final List<CartItem> items = new ArrayList<>();
    private final Listener listener;

    public CartAdapter(Listener listener) {
        this.listener = listener;
    }

    public void submit(List<CartItem> list) {
        items.clear();
        items.addAll(list);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_cart, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder h, int position) {
        CartItem c = items.get(position);
        h.name.setText(c.name);
        h.dosage.setText(c.dosage);
        h.price.setText(UiUtils.money(c.subtotal()));
        h.qty.setText(String.valueOf(c.quantity));
        UiUtils.bindCategoryIcon(h.iconWrap, h.icon, c.category);
        h.plus.setEnabled(c.quantity < c.stock);
        h.plus.setAlpha(c.quantity < c.stock ? 1f : 0.35f);
        h.minus.setOnClickListener(v -> listener.onQuantity(c, c.quantity - 1));
        h.plus.setOnClickListener(v -> {
            if (c.quantity < c.stock) listener.onQuantity(c, c.quantity + 1);
        });
        h.remove.setOnClickListener(v -> listener.onRemove(c));
    }

    @Override
    public int getItemCount() { return items.size(); }

    static class Holder extends RecyclerView.ViewHolder {
        final TextView name, dosage, price, qty;
        final ImageView icon;
        final View iconWrap, minus, plus, remove;

        Holder(View v) {
            super(v);
            name = v.findViewById(R.id.tvCartName);
            dosage = v.findViewById(R.id.tvCartDosage);
            price = v.findViewById(R.id.tvCartPrice);
            icon = v.findViewById(R.id.cartIcon);
            iconWrap = v.findViewById(R.id.cartIconWrap);
            remove = v.findViewById(R.id.btnCartRemove);
            View stepper = v.findViewById(R.id.cartStepper);
            qty = stepper.findViewById(R.id.tvQty);
            minus = stepper.findViewById(R.id.btnMinus);
            plus = stepper.findViewById(R.id.btnPlus);
        }
    }
}
