package com.example.medicalzone;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class AdminDBHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "medicalzone_admin_module.db";
    private static final int DATABASE_VERSION = 1;

    public static final String TABLE_ADMINS = "admins";
    public static final String COLUMN_ID = "id";
    public static final String COLUMN_EMAIL = "email";
    public static final String COLUMN_PASSWORD_HASH = "password_hash";
    public static final String COLUMN_SALT = "salt";

    private static final String CREATE_TABLE_ADMINS =
            "CREATE TABLE " + TABLE_ADMINS + " (" +
                    COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_EMAIL + " TEXT UNIQUE, " +
                    COLUMN_PASSWORD_HASH + " TEXT, " +
                    COLUMN_SALT + " TEXT" +
                    ");";

    public AdminDBHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE_ADMINS);
        // Seed default admin row with hashed password
        String salt = SecurityUtils.generateSalt();
        String hash = SecurityUtils.hashPassword("admin123", salt);

        ContentValues values = new ContentValues();
        values.put(COLUMN_EMAIL, "admin@medicalzone.com");
        values.put(COLUMN_PASSWORD_HASH, hash);
        values.put(COLUMN_SALT, salt);
        db.insert(TABLE_ADMINS, null, values);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ADMINS);
        onCreate(db);
    }

    public Cursor checkAdmin(String email, String rawPassword) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_ADMINS, null,
                COLUMN_EMAIL + "=?",
                new String[]{email}, null, null, null);
        if (cursor != null && cursor.moveToFirst()) {
            int hashIdx = cursor.getColumnIndex(COLUMN_PASSWORD_HASH);
            int saltIdx = cursor.getColumnIndex(COLUMN_SALT);
            if (hashIdx != -1 && saltIdx != -1) {
                String storedHash = cursor.getString(hashIdx);
                String storedSalt = cursor.getString(saltIdx);
                if (SecurityUtils.verifyPassword(rawPassword, storedHash, storedSalt)) {
                    return cursor;
                }
            }
            cursor.close();
        }
        return null;
    }

    public boolean verifyDoctorStatus(Context context, long doctorId, int status) {
        DoctorDBHelper doctorDBHelper = new DoctorDBHelper(context);
        boolean result = doctorDBHelper.updateVerificationStatus(doctorId, status);
        doctorDBHelper.close();
        return result;
    }
}
