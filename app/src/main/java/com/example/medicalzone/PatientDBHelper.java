package com.example.medicalzone;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class PatientDBHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "medicalzone_patient_module.db";
    private static final int DATABASE_VERSION = 1;

    public static final String TABLE_PATIENTS = "patients";
    public static final String COLUMN_ID = "id";
    public static final String COLUMN_EMAIL = "email";
    public static final String COLUMN_PASSWORD_HASH = "password_hash";
    public static final String COLUMN_SALT = "salt";
    public static final String COLUMN_NAME = "name";
    public static final String COLUMN_PHONE = "phone";
    public static final String COLUMN_AGE = "age";
    public static final String COLUMN_GENDER = "gender";
    public static final String COLUMN_PROFILE_SETUP = "profile_setup";

    public static final String TABLE_APPOINTMENTS = "appointments";
    public static final String COLUMN_APP_ID = "id";
    public static final String COLUMN_APP_PATIENT_ID = "patient_id";
    public static final String COLUMN_APP_DOCTOR_ID = "doctor_id";
    public static final String COLUMN_APP_DATE = "date";
    public static final String COLUMN_APP_TIME = "time";
    public static final String COLUMN_APP_STATUS = "status";

    public static final String TABLE_ORDERS = "orders";
    public static final String COLUMN_ORDER_ID = "id";
    public static final String COLUMN_ORDER_PATIENT_ID = "patient_id";
    public static final String COLUMN_ORDER_ITEMS = "items_summary";
    public static final String COLUMN_ORDER_TOTAL = "total_price";
    public static final String COLUMN_ORDER_STATUS = "status";
    public static final String COLUMN_ORDER_DATE = "date";

    private static final String CREATE_TABLE_PATIENTS =
            "CREATE TABLE " + TABLE_PATIENTS + " (" +
                    COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_EMAIL + " TEXT UNIQUE, " +
                    COLUMN_PASSWORD_HASH + " TEXT, " +
                    COLUMN_SALT + " TEXT, " +
                    COLUMN_NAME + " TEXT, " +
                    COLUMN_PHONE + " TEXT, " +
                    COLUMN_AGE + " TEXT, " +
                    COLUMN_GENDER + " TEXT, " +
                    COLUMN_PROFILE_SETUP + " INTEGER DEFAULT 0" +
                    ");";

    private static final String CREATE_TABLE_APPOINTMENTS =
            "CREATE TABLE " + TABLE_APPOINTMENTS + " (" +
                    COLUMN_APP_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_APP_PATIENT_ID + " INTEGER, " +
                    COLUMN_APP_DOCTOR_ID + " INTEGER, " +
                    COLUMN_APP_DATE + " TEXT, " +
                    COLUMN_APP_TIME + " TEXT, " +
                    COLUMN_APP_STATUS + " TEXT" +
                    ");";

    private static final String CREATE_TABLE_ORDERS =
            "CREATE TABLE " + TABLE_ORDERS + " (" +
                    COLUMN_ORDER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_ORDER_PATIENT_ID + " INTEGER, " +
                    COLUMN_ORDER_ITEMS + " TEXT, " +
                    COLUMN_ORDER_TOTAL + " REAL, " +
                    COLUMN_ORDER_STATUS + " TEXT, " +
                    COLUMN_ORDER_DATE + " TEXT" +
                    ");";

    public PatientDBHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE_PATIENTS);
        db.execSQL(CREATE_TABLE_APPOINTMENTS);
        db.execSQL(CREATE_TABLE_ORDERS);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PATIENTS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_APPOINTMENTS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ORDERS);
        onCreate(db);
    }

    public long registerPatient(String email, String rawPassword) {
        SQLiteDatabase db = this.getWritableDatabase();
        String salt = SecurityUtils.generateSalt();
        String hash = SecurityUtils.hashPassword(rawPassword, salt);

        ContentValues values = new ContentValues();
        values.put(COLUMN_EMAIL, email);
        values.put(COLUMN_PASSWORD_HASH, hash);
        values.put(COLUMN_SALT, salt);
        values.put(COLUMN_PROFILE_SETUP, 0);
        return db.insert(TABLE_PATIENTS, null, values);
    }

    public Cursor checkPatient(String email, String rawPassword) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_PATIENTS, null,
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

    public Cursor getPatientById(long id) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.query(TABLE_PATIENTS, null,
                COLUMN_ID + "=?",
                new String[]{String.valueOf(id)}, null, null, null);
    }

    public Cursor getAllPatients() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.query(TABLE_PATIENTS, null, null, null, null, null, null);
    }

    public boolean deletePatient(long id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.delete(TABLE_PATIENTS, COLUMN_ID + "=?", new String[]{String.valueOf(id)});
        return rows > 0;
    }

    public int getPatientCount() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_PATIENTS, null);
        int count = 0;
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                count = cursor.getInt(0);
            }
            cursor.close();
        }
        return count;
    }

    public boolean updateProfile(long id, String name, String phone, String age, String gender) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_NAME, name);
        values.put(COLUMN_PHONE, phone);
        values.put(COLUMN_AGE, age);
        values.put(COLUMN_GENDER, gender);
        values.put(COLUMN_PROFILE_SETUP, 1);
        int rows = db.update(TABLE_PATIENTS, values, COLUMN_ID + "=?", new String[]{String.valueOf(id)});
        return rows > 0;
    }

    public boolean isAppointmentBooked(long doctorId, String date, String time) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_APPOINTMENTS, null,
                COLUMN_APP_DOCTOR_ID + "=? AND " + COLUMN_APP_DATE + "=? AND " + COLUMN_APP_TIME + "=? AND " + COLUMN_APP_STATUS + "!=?",
                new String[]{String.valueOf(doctorId), date, time, "CANCELLED"}, null, null, null);
        boolean exists = (cursor != null && cursor.getCount() > 0);
        if (cursor != null) cursor.close();
        return exists;
    }

    public long addAppointment(long patientId, long doctorId, String date, String time, String status) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_APP_PATIENT_ID, patientId);
        values.put(COLUMN_APP_DOCTOR_ID, doctorId);
        values.put(COLUMN_APP_DATE, date);
        values.put(COLUMN_APP_TIME, time);
        values.put(COLUMN_APP_STATUS, status);
        return db.insert(TABLE_APPOINTMENTS, null, values);
    }

    public Cursor getAppointmentsForPatient(long patientId) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.query(TABLE_APPOINTMENTS, null,
                COLUMN_APP_PATIENT_ID + "=?",
                new String[]{String.valueOf(patientId)}, null, null, COLUMN_APP_ID + " DESC");
    }

    public Cursor getAppointmentsForDoctor(long doctorId) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.query(TABLE_APPOINTMENTS, null,
                COLUMN_APP_DOCTOR_ID + "=?",
                new String[]{String.valueOf(doctorId)}, null, null, COLUMN_APP_ID + " DESC");
    }

    public Cursor getAppointmentById(long appointmentId) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.query(TABLE_APPOINTMENTS, null,
                COLUMN_APP_ID + "=?",
                new String[]{String.valueOf(appointmentId)}, null, null, null);
    }

    public boolean updateAppointmentStatus(long appointmentId, String status) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_APP_STATUS, status);
        int rows = db.update(TABLE_APPOINTMENTS, values, COLUMN_APP_ID + "=?", new String[]{String.valueOf(appointmentId)});
        return rows > 0;
    }

    public Cursor getAssignedPatientsForDoctor(long doctorId) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT DISTINCT p.* FROM " + TABLE_PATIENTS + " p " +
                "INNER JOIN " + TABLE_APPOINTMENTS + " a ON p." + COLUMN_ID + " = a." + COLUMN_APP_PATIENT_ID +
                " WHERE a." + COLUMN_APP_DOCTOR_ID + " = ?";
        return db.rawQuery(query, new String[]{String.valueOf(doctorId)});
    }

    public long addOrder(long patientId, String itemsSummary, double totalPrice, String status, String date) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_ORDER_PATIENT_ID, patientId);
        values.put(COLUMN_ORDER_ITEMS, itemsSummary);
        values.put(COLUMN_ORDER_TOTAL, totalPrice);
        values.put(COLUMN_ORDER_STATUS, status);
        values.put(COLUMN_ORDER_DATE, date);
        return db.insert(TABLE_ORDERS, null, values);
    }

    public Cursor getOrdersForPatient(long patientId) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.query(TABLE_ORDERS, null,
                COLUMN_ORDER_PATIENT_ID + "=?",
                new String[]{String.valueOf(patientId)}, null, null, COLUMN_ORDER_ID + " DESC");
    }
}
