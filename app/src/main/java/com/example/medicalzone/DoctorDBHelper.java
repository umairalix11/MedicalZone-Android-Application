package com.example.medicalzone;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DoctorDBHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "medicalzone_doctor.db";
    private static final int DATABASE_VERSION = 1;

    public static final String TABLE_DOCTORS = "doctors";
    public static final String COLUMN_ID = "id";
    public static final String COLUMN_EMAIL = "email";
    public static final String COLUMN_PASSWORD = "password";
    public static final String COLUMN_SPECIALIZATION = "specialization";
    public static final String COLUMN_LICENSE = "license_number";
    public static final String COLUMN_NAME = "name";
    public static final String COLUMN_PHONE = "phone";
    public static final String COLUMN_PROFILE_SETUP = "profile_setup";

    private static final String TABLE_CREATE =
            "CREATE TABLE " + TABLE_DOCTORS + " (" +
                    COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_EMAIL + " TEXT UNIQUE, " +
                    COLUMN_PASSWORD + " TEXT, " +
                    COLUMN_SPECIALIZATION + " TEXT, " +
                    COLUMN_LICENSE + " TEXT, " +
                    COLUMN_NAME + " TEXT, " +
                    COLUMN_PHONE + " TEXT, " +
                    COLUMN_PROFILE_SETUP + " INTEGER DEFAULT 0" +
                    ");";

    public DoctorDBHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(TABLE_CREATE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_DOCTORS);
        onCreate(db);
    }

    public long registerDoctor(String email, String password, String specialization, String licenseNumber) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_EMAIL, email);
        values.put(COLUMN_PASSWORD, password);
        values.put(COLUMN_SPECIALIZATION, specialization);
        values.put(COLUMN_LICENSE, licenseNumber);
        values.put(COLUMN_PROFILE_SETUP, 0);
        return db.insert(TABLE_DOCTORS, null, values);
    }

    public Cursor checkDoctor(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.query(TABLE_DOCTORS, null,
                COLUMN_EMAIL + "=? AND " + COLUMN_PASSWORD + "=?",
                new String[]{email, password}, null, null, null);
    }

    public Cursor getDoctorById(long id) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.query(TABLE_DOCTORS, null,
                COLUMN_ID + "=?",
                new String[]{String.valueOf(id)}, null, null, null);
    }

    public boolean updateProfile(long id, String name, String phone, String specialization, String licenseNumber) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_NAME, name);
        values.put(COLUMN_PHONE, phone);
        values.put(COLUMN_SPECIALIZATION, specialization);
        values.put(COLUMN_LICENSE, licenseNumber);
        values.put(COLUMN_PROFILE_SETUP, 1);
        int rows = db.update(TABLE_DOCTORS, values, COLUMN_ID + "=?", new String[]{String.valueOf(id)});
        return rows > 0;
    }
}
