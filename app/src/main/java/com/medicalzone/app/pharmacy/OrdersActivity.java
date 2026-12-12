package com.medicalzone.app.pharmacy;

import android.os.Bundle;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.medicalzone.app.BaseActivity;
import com.medicalzone.app.R;
import com.medicalzone.app.adapters.OrderAdapter;
import com.medicalzone.app.database.PatientDBHelper;
import com.medicalzone.app.models.Order;
import com.medicalzone.app.utils.UiUtils;

import java.util.List;

/** Pharmacy order history for the patient. */
public class OrdersActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_list);
        setupToolbar("Order history");

        RecyclerView rv = findViewById(R.id.recycler);
        rv.setLayoutManager(new LinearLayoutManager(this));
        OrderAdapter adapter = new OrderAdapter();
        rv.setAdapter(adapter);
        List<Order> orders = new PatientDBHelper(this).getOrders(userId());
        adapter.submit(orders);
        UiUtils.setupEmpty(findViewById(R.id.emptyState), R.drawable.ic_receipt, "No orders yet",
                "Medicines you order will be listed here.");
        UiUtils.toggleEmpty(findViewById(R.id.emptyState), rv, orders.isEmpty());
    }
}
