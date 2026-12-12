package com.medicalzone.app.database;

import android.content.Context;
import android.database.Cursor;

import com.medicalzone.app.models.DashboardStats;
import com.medicalzone.app.models.Medicine;
import com.medicalzone.app.utils.DateUtils;
import com.medicalzone.app.utils.PasswordUtils;

/** Administrator credentials and system-wide summaries. */
public class AdminDBHelper {
    private final DBHelperUtils helper;

    public AdminDBHelper(Context context) {
        helper = DBHelperUtils.getInstance(context);
    }

    /** @return admin id, or -1 when the credentials are wrong. */
    public long login(String username, String password) {
        Cursor c = helper.getReadableDatabase().rawQuery("SELECT id, password FROM admins WHERE username = ?",
                new String[]{username.trim()});
        try {
            if (c.moveToFirst() && PasswordUtils.verify(password, c.getString(1))) return c.getLong(0);
            return -1;
        } finally {
            DBHelperUtils.close(c);
        }
    }

    public String getName(long id) {
        Cursor c = helper.getReadableDatabase().rawQuery("SELECT name FROM admins WHERE id = ?",
                new String[]{String.valueOf(id)});
        try {
            return c.moveToFirst() ? c.getString(0) : "Administrator";
        } finally {
            DBHelperUtils.close(c);
        }
    }

    public DashboardStats getStats() {
        DashboardStats s = new DashboardStats();
        s.doctors = (int) helper.scalar("SELECT COUNT(*) FROM doctors WHERE verified = 1");
        s.pendingDoctors = (int) helper.scalar("SELECT COUNT(*) FROM doctors WHERE verified = 0");
        s.patients = (int) helper.scalar("SELECT COUNT(*) FROM patients");
        s.appointments = (int) helper.scalar("SELECT COUNT(*) FROM appointments WHERE status != 'CANCELLED'");
        s.appointmentsToday = (int) helper.scalar("SELECT COUNT(*) FROM appointments WHERE date = ? AND status != 'CANCELLED'",
                DateUtils.today());
        s.medicines = (int) helper.scalar("SELECT COUNT(*) FROM medicines");
        s.lowStock = (int) helper.scalar("SELECT COUNT(*) FROM medicines WHERE stock <= ?",
                String.valueOf(Medicine.LOW_STOCK_THRESHOLD));
        s.orders = (int) helper.scalar("SELECT COUNT(*) FROM orders");
        s.revenue = helper.scalar("SELECT SUM(total) FROM orders");
        return s;
    }
}
