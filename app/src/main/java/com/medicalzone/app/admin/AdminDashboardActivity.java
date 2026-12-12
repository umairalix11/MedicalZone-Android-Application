package com.medicalzone.app.admin;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.DrawableRes;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.medicalzone.app.BaseActivity;
import com.medicalzone.app.R;
import com.medicalzone.app.adapters.StatAdapter;
import com.medicalzone.app.auth.LoginRegisterActivity;
import com.medicalzone.app.database.AdminDBHelper;
import com.medicalzone.app.database.InventoryManager;
import com.medicalzone.app.models.DashboardStats;
import com.medicalzone.app.models.Medicine;
import com.medicalzone.app.models.StatItem;
import com.medicalzone.app.utils.Constants;
import com.medicalzone.app.utils.DateUtils;
import com.medicalzone.app.utils.UiUtils;

import java.util.ArrayList;
import java.util.List;

/** Executive overview: horizontal KPI cards, management shortcuts and low-stock alerts. */
public class AdminDashboardActivity extends BaseActivity {
    private AdminDBHelper db;
    private InventoryManager inventory;
    private StatAdapter stats;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);
        UiUtils.statusBar(this, R.color.mz_primary_mid, false);
        db = new AdminDBHelper(this);
        inventory = new InventoryManager(this);

        ((TextView) findViewById(R.id.tvAdminName)).setText(session.getName());
        ((TextView) findViewById(R.id.tvAdminDate)).setText(DateUtils.prettyLong(DateUtils.today()));

        RecyclerView rv = findViewById(R.id.rvStats);
        rv.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        stats = new StatAdapter();
        rv.setAdapter(stats);

        findViewById(R.id.btnAdminLogout).setOnClickListener(v ->
                UiUtils.confirm(this, "Sign out?", "You'll return to the welcome screen.", "Sign out", () -> {
                    session.logout();
                    UiUtils.openFresh(this, LoginRegisterActivity.class);
                }));
        findViewById(R.id.btnSeeInventory).setOnClickListener(v -> open(ManageInventoryActivity.class));
    }

    @Override
    protected void onResume() {
        super.onResume();
        DashboardStats s = db.getStats();
        ((TextView) findViewById(R.id.tvAdminHeadline)).setText(
                s.appointmentsToday == 1 ? "1 visit today" : s.appointmentsToday + " visits today");

        List<StatItem> items = new ArrayList<>();
        items.add(new StatItem("Doctors", String.valueOf(s.doctors),
                s.pendingDoctors > 0 ? s.pendingDoctors + " awaiting review" : "All verified",
                R.drawable.ic_medical, R.color.tint_teal, R.color.tint_teal_bg));
        items.add(new StatItem("Patients", String.valueOf(s.patients), "Registered",
                R.drawable.ic_people, R.color.tint_blue, R.color.tint_blue_bg));
        items.add(new StatItem("Appointments", String.valueOf(s.appointments), "Active and past",
                R.drawable.ic_calendar, R.color.tint_violet, R.color.tint_violet_bg));
        items.add(new StatItem("Revenue", UiUtils.money(s.revenue), s.orders + " pharmacy orders",
                R.drawable.ic_wallet, R.color.tint_green, R.color.tint_green_bg));
        items.add(new StatItem("Medicines", String.valueOf(s.medicines), s.lowStock + " low on stock",
                R.drawable.ic_inventory, R.color.tint_amber, R.color.tint_amber_bg));
        stats.submit(items);

        row(R.id.rowManageDoctors, R.drawable.ic_medical, "Doctors", "Verify, add and edit physicians",
                s.pendingDoctors, ManageDoctorsActivity.class);
        row(R.id.rowManagePatients, R.drawable.ic_people, "Patients", "Records and account oversight",
                0, ManagePatientsActivity.class);
        row(R.id.rowManageInventory, R.drawable.ic_inventory, "Pharmacy inventory", "Add stock and update medicines",
                s.lowStock, ManageInventoryActivity.class);

        bindLowStock();
    }

    private void bindLowStock() {
        LinearLayout list = findViewById(R.id.lowStockList);
        list.removeAllViews();
        List<Medicine> low = inventory.getLowStock(5);
        if (low.isEmpty()) {
            TextView ok = new TextView(this);
            ok.setText("Everything is well stocked.");
            ok.setTextAppearance(R.style.Text_MZ_Secondary);
            int p = UiUtils.dp(this, 18);
            ok.setPadding(p, p, p, p);
            list.addView(ok);
            return;
        }
        for (Medicine m : low) {
            View row = LayoutInflater.from(this).inflate(R.layout.item_menu_row, list, false);
            ImageView icon = row.findViewById(R.id.menuIcon);
            icon.setImageResource(R.drawable.ic_pill);
            UiUtils.bindCategoryIcon(row.findViewById(R.id.menuIconWrap), icon, m.category);
            ((TextView) row.findViewById(R.id.menuTitle)).setText(m.name);
            TextView sub = row.findViewById(R.id.menuSubtitle);
            sub.setVisibility(View.VISIBLE);
            sub.setText(m.dosage);
            TextView badge = row.findViewById(R.id.menuBadge);
            badge.setVisibility(View.VISIBLE);
            badge.setText(m.stock == 0 ? "Out" : m.stock + " left");
            UiUtils.tintBackground(badge, m.stock == 0 ? R.color.tint_red : R.color.tint_amber);
            row.setOnClickListener(v -> {
                Intent i = new Intent(this, UpdateMedicineActivity.class);
                i.putExtra(Constants.EXTRA_ID, m.id);
                startActivity(i);
            });
            list.addView(row, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));
        }
    }

    private void row(int id, @DrawableRes int icon, String title, String subtitle, int badgeCount, Class<?> target) {
        View row = findViewById(id);
        ((ImageView) row.findViewById(R.id.menuIcon)).setImageResource(icon);
        ((TextView) row.findViewById(R.id.menuTitle)).setText(title);
        TextView sub = row.findViewById(R.id.menuSubtitle);
        sub.setVisibility(View.VISIBLE);
        sub.setText(subtitle);
        TextView badge = row.findViewById(R.id.menuBadge);
        badge.setVisibility(badgeCount > 0 ? View.VISIBLE : View.GONE);
        badge.setText(String.valueOf(badgeCount));
        row.setOnClickListener(v -> open(target));
    }

    private void open(Class<?> target) {
        startActivity(new Intent(this, target));
    }
}
