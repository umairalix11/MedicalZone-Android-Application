package com.medicalzone.app.utils;

import android.content.Context;
import android.content.SharedPreferences;

/** Persists the signed-in role and user id so each portal stays isolated. */
public class SessionManager {
    public static final String ROLE_PATIENT = "patient";
    public static final String ROLE_DOCTOR = "doctor";
    public static final String ROLE_ADMIN = "admin";

    private static final String PREFS = "mz_session";
    private static final String KEY_ROLE = "role";
    private static final String KEY_ID = "user_id";
    private static final String KEY_NAME = "name";

    private final SharedPreferences prefs;

    public SessionManager(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public void login(String role, long userId, String name) {
        prefs.edit()
                .putString(KEY_ROLE, role)
                .putLong(KEY_ID, userId)
                .putString(KEY_NAME, name)
                .apply();
    }

    public boolean isLoggedIn() {
        return prefs.getString(KEY_ROLE, null) != null && prefs.getLong(KEY_ID, -1) > 0;
    }

    public String getRole() { return prefs.getString(KEY_ROLE, ""); }

    public long getUserId() { return prefs.getLong(KEY_ID, -1); }

    public String getName() { return prefs.getString(KEY_NAME, ""); }

    public void setName(String name) { prefs.edit().putString(KEY_NAME, name).apply(); }

    public boolean is(String role) { return role.equals(getRole()); }

    public void logout() { prefs.edit().clear().apply(); }
}
