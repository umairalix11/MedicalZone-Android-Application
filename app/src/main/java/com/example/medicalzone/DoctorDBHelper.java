package com.example.medicalzone;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DoctorDBHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "medicalzone_doctor_module.db";
    private static final int DATABASE_VERSION = 1;

    public static final String TABLE_DOCTORS = "doctors";
    public static final String COLUMN_ID = "id";
    public static final String COLUMN_EMAIL = "email";
    public static final String COLUMN_PASSWORD_HASH = "password_hash";
    public static final String COLUMN_SALT = "salt";
    public static final String COLUMN_SPECIALIZATION = "specialization";
    public static final String COLUMN_LICENSE = "license_number";
    public static final String COLUMN_NAME = "name";
    public static final String COLUMN_PHONE = "phone";
    public static final String COLUMN_VERIFICATION_STATUS = "verification_status"; // 0: Pending, 1: Approved, 2: Rejected
    public static final String COLUMN_PROFILE_SETUP = "profile_setup";

    public static final String TABLE_AVAILABILITY = "doctor_availability";
    public static final String COLUMN_AVAIL_ID = "id";
    public static final String COLUMN_AVAIL_DOCTOR_ID = "doctor_id";
    public static final String COLUMN_AVAIL_DAY = "day_of_week";
    public static final String COLUMN_AVAIL_TIME = "time_slot";

    private static final String CREATE_TABLE_DOCTORS =
            "CREATE TABLE " + TABLE_DOCTORS + " (" +
                    COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_EMAIL + " TEXT UNIQUE, " +
                    COLUMN_PASSWORD_HASH + " TEXT, " +
                    COLUMN_SALT + " TEXT, " +
                    COLUMN_SPECIALIZATION + " TEXT, " +
                    COLUMN_LICENSE + " TEXT, " +
                    COLUMN_NAME + " TEXT, " +
                    COLUMN_PHONE + " TEXT, " +
                    COLUMN_VERIFICATION_STATUS + " INTEGER DEFAULT 0, " +
                    COLUMN_PROFILE_SETUP + " INTEGER DEFAULT 0" +
                    ");";

    private static final String CREATE_TABLE_AVAILABILITY =
            "CREATE TABLE " + TABLE_AVAILABILITY + " (" +
                    COLUMN_AVAIL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_AVAIL_DOCTOR_ID + " INTEGER, " +
                    COLUMN_AVAIL_DAY + " TEXT, " +
                    COLUMN_AVAIL_TIME + " TEXT" +
                    ");";

    public DoctorDBHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE_DOCTORS);
        db.execSQL(CREATE_TABLE_AVAILABILITY);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_DOCTORS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_AVAILABILITY);
        onCreate(db);
    }

    public long registerDoctor(String email, String rawPassword, String specialization, String licenseNumber) {
        SQLiteDatabase db = this.getWritableDatabase();
        String salt = SecurityUtils.generateSalt();
        String hash = SecurityUtils.hashPassword(rawPassword, salt);

        ContentValues values = new ContentValues();
        values.put(COLUMN_EMAIL, email);
        values.put(COLUMN_PASSWORD_HASH, hash);
        values.put(COLUMN_SALT, salt);
        values.put(COLUMN_SPECIALIZATION, specialization);
        values.put(COLUMN_LICENSE, licenseNumber);
        values.put(COLUMN_VERIFICATION_STATUS, 0); // 0 = Pending
        values.put(COLUMN_PROFILE_SETUP, 0);
        return db.insert(TABLE_DOCTORS, null, values);
    }

    public Cursor checkDoctor(String email, String rawPassword) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_DOCTORS, null,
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

    public Cursor getDoctorById(long id) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.query(TABLE_DOCTORS, null,
                COLUMN_ID + "=?",
                new String[]{String.valueOf(id)}, null, null, null);
    }

    public Cursor getAllDoctors() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.query(TABLE_DOCTORS, null, null, null, null, null, null);
    }

    public Cursor getApprovedDoctors() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.query(TABLE_DOCTORS, null,
                COLUMN_VERIFICATION_STATUS + "=?",
                new String[]{"1"}, null, null, null);
    }

    public Cursor getDoctorsBySpecialization(String specialization) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.query(TABLE_DOCTORS, null,
                COLUMN_VERIFICATION_STATUS + "=? AND " + COLUMN_SPECIALIZATION + "=?",
                new String[]{"1", specialization}, null, null, null);
    }

    public boolean deleteDoctor(long id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.delete(TABLE_DOCTORS, COLUMN_ID + "=?", new String[]{String.valueOf(id)});
        return rows > 0;
    }

    public int getDoctorCount() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_DOCTORS, null);
        int count = 0;
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                count = cursor.getInt(0);
            }
            cursor.close();
        }
        return count;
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

    public boolean updateVerificationStatus(long doctorId, int status) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_VERIFICATION_STATUS, status);
        int rows = db.update(TABLE_DOCTORS, values, COLUMN_ID + "=?", new String[]{String.valueOf(doctorId)});
        return rows > 0;
    }

    public long addAvailability(long doctorId, String day, String timeSlot) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_AVAIL_DOCTOR_ID, doctorId);
        values.put(COLUMN_AVAIL_DAY, day);
        values.put(COLUMN_AVAIL_TIME, timeSlot);
        return db.insert(TABLE_AVAILABILITY, null, values);
    }

    public Cursor getAvailabilityForDoctor(long doctorId) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.query(TABLE_AVAILABILITY, null,
                COLUMN_AVAIL_DOCTOR_ID + "=?",
                new String[]{String.valueOf(doctorId)}, null, null, null);
    }
}
