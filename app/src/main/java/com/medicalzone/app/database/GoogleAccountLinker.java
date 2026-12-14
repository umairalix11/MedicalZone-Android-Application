package com.medicalzone.app.database;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.medicalzone.app.utils.DateUtils;
import com.medicalzone.app.utils.PasswordUtils;

import java.security.SecureRandom;
import java.util.Locale;

/**
 * Shared find-or-create logic behind "Continue with Google" for the patients and doctors tables.
 *
 * Order of checks:
 *  1. A row already linked to this Google account (google_id) signs in directly.
 *  2. A row with the same email (registered with a password) gets Google linked to it,
 *     but only when Google says the email is verified.
 *  3. The same email in the other role's table is refused, so one Gmail cannot be both
 *     a patient and a doctor.
 *  4. Otherwise a new row is created with a random password hash (the user never types one).
 */
final class GoogleAccountLinker {
    static final String PROVIDER_EMAIL = "email";
    static final String PROVIDER_GOOGLE = "google";
    static final String PROVIDER_BOTH = "email+google";

    private GoogleAccountLinker() { }

    static GoogleSignInResult signIn(DBHelperUtils helper, String table, String otherTable, String otherRole,
                                     String googleId, String email, String name, boolean emailVerified,
                                     ContentValues newRowExtras) {
        if (googleId == null || googleId.isEmpty() || email == null || email.trim().isEmpty()) {
            return GoogleSignInResult.failed("Google didn't share an account id and email. Please try again.");
        }
        String mail = normalize(email);
        SQLiteDatabase db = helper.getWritableDatabase();

        // 1. Already linked
        Cursor c = db.rawQuery("SELECT id, name FROM " + table + " WHERE google_id = ?", new String[]{googleId});
        try {
            if (c.moveToFirst()) {
                return GoogleSignInResult.existing(DBHelperUtils.lng(c, "id"), DBHelperUtils.str(c, "name"), false);
            }
        } finally {
            DBHelperUtils.close(c);
        }

        // 2. Same email, created with a password earlier
        c = db.rawQuery("SELECT id, name, google_id, auth_provider FROM " + table + " WHERE email = ?", new String[]{mail});
        try {
            if (c.moveToFirst()) {
                long id = DBHelperUtils.lng(c, "id");
                String linkedTo = DBHelperUtils.str(c, "google_id");
                if (linkedTo != null && !linkedTo.isEmpty() && !linkedTo.equals(googleId)) {
                    return GoogleSignInResult.failed("This email is already linked to a different Google account.");
                }
                if (!emailVerified) {
                    return GoogleSignInResult.failed("Google hasn't verified this email yet, so it can't be linked. "
                            + "Sign in with your password instead.");
                }
                ContentValues v = new ContentValues();
                v.put("google_id", googleId);
                v.put("auth_provider", PROVIDER_BOTH);
                db.update(table, v, "id = ?", new String[]{String.valueOf(id)});
                return GoogleSignInResult.existing(id, DBHelperUtils.str(c, "name"), true);
            }
        } finally {
            DBHelperUtils.close(c);
        }

        // 3. One Gmail, one role
        c = db.rawQuery("SELECT id FROM " + otherTable + " WHERE email = ?", new String[]{mail});
        try {
            if (c.moveToFirst()) {
                return GoogleSignInResult.failed("This Google account is already registered as a " + otherRole
                        + ". Use a different Google account, or sign in from the " + otherRole + " portal.");
            }
        } finally {
            DBHelperUtils.close(c);
        }

        // 4. New account
        String display = name == null || name.trim().isEmpty() ? mail.substring(0, Math.max(1, mail.indexOf('@'))) : name.trim();
        ContentValues v = newRowExtras == null ? new ContentValues() : new ContentValues(newRowExtras);
        v.put("name", display);
        v.put("email", mail);
        v.put("phone", "");
        v.put("password", PasswordUtils.hash(randomSecret()));
        v.put("google_id", googleId);
        v.put("auth_provider", PROVIDER_GOOGLE);
        v.put("created_at", DateUtils.nowStamp());
        long id = db.insert(table, null, v);
        if (id < 0) return GoogleSignInResult.failed("Couldn't create your account. Please try again.");
        return GoogleSignInResult.created(id, display);
    }

    /** @return "email", "google", "email+google", or null when no account uses this email. */
    static String providerFor(DBHelperUtils helper, String table, String email) {
        Cursor c = helper.getReadableDatabase().rawQuery(
                "SELECT auth_provider FROM " + table + " WHERE email = ?", new String[]{normalize(email)});
        try {
            if (!c.moveToFirst()) return null;
            String p = DBHelperUtils.str(c, "auth_provider");
            return p == null || p.isEmpty() ? PROVIDER_EMAIL : p;
        } finally {
            DBHelperUtils.close(c);
        }
    }

    private static String randomSecret() {
        byte[] b = new byte[24];
        new SecureRandom().nextBytes(b);
        StringBuilder sb = new StringBuilder();
        for (byte x : b) sb.append(String.format(Locale.ROOT, "%02x", x));
        return sb.toString();
    }

    private static String normalize(String email) {
        return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
    }
}
