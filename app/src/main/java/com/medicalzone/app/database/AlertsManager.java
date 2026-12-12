package com.medicalzone.app.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;

import com.medicalzone.app.models.AppNotification;

import java.util.ArrayList;
import java.util.List;

/** In-app notification feed for patients and doctors. */
public class AlertsManager {
    private final DBHelperUtils helper;

    public AlertsManager(Context context) {
        helper = DBHelperUtils.getInstance(context);
    }

    public void add(String role, long userId, String title, String message) {
        helper.addNotification(role, userId, title, message);
    }

    public List<AppNotification> getAll(String role, long userId) {
        List<AppNotification> list = new ArrayList<>();
        Cursor c = helper.getReadableDatabase().rawQuery(
                "SELECT * FROM notifications WHERE user_role = ? AND user_id = ? ORDER BY id DESC",
                new String[]{role, String.valueOf(userId)});
        try {
            while (c.moveToNext()) {
                AppNotification n = new AppNotification();
                n.id = DBHelperUtils.lng(c, "id");
                n.title = DBHelperUtils.str(c, "title");
                n.message = DBHelperUtils.str(c, "message");
                n.createdAt = DBHelperUtils.str(c, "created_at");
                n.read = DBHelperUtils.integer(c, "is_read") == 1;
                list.add(n);
            }
        } finally {
            DBHelperUtils.close(c);
        }
        return list;
    }

    public int unreadCount(String role, long userId) {
        return (int) helper.scalar("SELECT COUNT(*) FROM notifications WHERE user_role = ? AND user_id = ? AND is_read = 0",
                role, String.valueOf(userId));
    }

    public void markAllRead(String role, long userId) {
        ContentValues v = new ContentValues();
        v.put("is_read", 1);
        helper.getWritableDatabase().update(DBHelperUtils.T_NOTIFICATIONS, v, "user_role = ? AND user_id = ?",
                new String[]{role, String.valueOf(userId)});
    }

    public void clear(String role, long userId) {
        helper.getWritableDatabase().delete(DBHelperUtils.T_NOTIFICATIONS, "user_role = ? AND user_id = ?",
                new String[]{role, String.valueOf(userId)});
    }
}
