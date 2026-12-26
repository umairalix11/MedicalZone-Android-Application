package com.medicalzone.app.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.medicalzone.app.models.Appointment;
import com.medicalzone.app.utils.DateUtils;
import com.medicalzone.app.utils.PasswordUtils;

/**
 * Central SQLite connection (singleton). Owns the schema, seed data and shared
 * cursor helpers. Domain helpers (PatientDBHelper, DoctorDBHelper, ...) use it.
 */
public class DBHelperUtils extends SQLiteOpenHelper {
    private static final String DB_NAME = "medicalzone.db";
    /** v1: initial schema. v2: reports.source + reports.extracted_text (paper report scanning). */
    private static final int DB_VERSION = 5;

    public static final String T_PATIENTS = "patients";
    public static final String T_DOCTORS = "doctors";
    public static final String T_ADMINS = "admins";
    public static final String T_APPOINTMENTS = "appointments";
    public static final String T_MEDICINES = "medicines";
    public static final String T_CART = "cart";
    public static final String T_ORDERS = "orders";
    public static final String T_LAB_TESTS = "lab_tests";
    public static final String T_LAB_BOOKINGS = "lab_bookings";
    public static final String T_REPORTS = "reports";
    public static final String T_NOTIFICATIONS = "notifications";

    /** Appointment rows joined with doctor and patient details. */
    static final String APPOINTMENT_SELECT =
            "SELECT a.id, a.patient_id, a.doctor_id, a.date, a.time, a.reason, a.status, "
                    + "d.name AS doctor_name, d.specialization, d.fee, "
                    + "p.name AS patient_name, p.age AS patient_age, p.gender AS patient_gender, p.phone AS patient_phone "
                    + "FROM appointments a "
                    + "JOIN doctors d ON d.id = a.doctor_id "
                    + "JOIN patients p ON p.id = a.patient_id ";

    private static DBHelperUtils instance;

    public static synchronized DBHelperUtils getInstance(Context context) {
        if (instance == null) instance = new DBHelperUtils(context.getApplicationContext());
        return instance;
    }

    private DBHelperUtils(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE patients (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL, "
                + "email TEXT NOT NULL UNIQUE, phone TEXT, password TEXT NOT NULL, age INTEGER DEFAULT 0, "
                + "gender TEXT, blood_group TEXT, address TEXT, allergies TEXT, created_at TEXT, "
                + "google_id TEXT, auth_provider TEXT DEFAULT 'email')");
        db.execSQL("CREATE TABLE doctors (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL, "
                + "email TEXT NOT NULL UNIQUE, phone TEXT, password TEXT NOT NULL, specialization TEXT, "
                + "qualification TEXT, experience INTEGER DEFAULT 0, fee REAL DEFAULT 0, hospital TEXT, about TEXT, "
                + "rating REAL DEFAULT 4.5, verified INTEGER DEFAULT 0, created_at TEXT, "
                + "google_id TEXT, auth_provider TEXT DEFAULT 'email')");
        db.execSQL("CREATE TABLE admins (id INTEGER PRIMARY KEY AUTOINCREMENT, username TEXT NOT NULL UNIQUE, "
                + "password TEXT NOT NULL, name TEXT)");
        db.execSQL("CREATE TABLE appointments (id INTEGER PRIMARY KEY AUTOINCREMENT, patient_id INTEGER NOT NULL, "
                + "doctor_id INTEGER NOT NULL, date TEXT NOT NULL, time TEXT NOT NULL, reason TEXT, "
                + "status TEXT NOT NULL DEFAULT 'PENDING', created_at TEXT, "
                + "FOREIGN KEY(patient_id) REFERENCES patients(id) ON DELETE CASCADE, "
                + "FOREIGN KEY(doctor_id) REFERENCES doctors(id) ON DELETE CASCADE)");
        db.execSQL("CREATE TABLE medicines (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL, "
                + "category TEXT, dosage TEXT, manufacturer TEXT, price REAL NOT NULL, stock INTEGER NOT NULL DEFAULT 0, "
                + "description TEXT, requires_rx INTEGER DEFAULT 0)");
        db.execSQL("CREATE TABLE cart (id INTEGER PRIMARY KEY AUTOINCREMENT, patient_id INTEGER NOT NULL, "
                + "medicine_id INTEGER NOT NULL, quantity INTEGER NOT NULL DEFAULT 1, UNIQUE(patient_id, medicine_id), "
                + "FOREIGN KEY(patient_id) REFERENCES patients(id) ON DELETE CASCADE, "
                + "FOREIGN KEY(medicine_id) REFERENCES medicines(id) ON DELETE CASCADE)");
        db.execSQL("CREATE TABLE orders (id INTEGER PRIMARY KEY AUTOINCREMENT, patient_id INTEGER NOT NULL, "
                + "total REAL, items_summary TEXT, item_count INTEGER, status TEXT, address TEXT, created_at TEXT, "
                + "FOREIGN KEY(patient_id) REFERENCES patients(id) ON DELETE CASCADE)");
        db.execSQL("CREATE TABLE lab_tests (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL, category TEXT, "
                + "price REAL, duration TEXT, fasting INTEGER DEFAULT 0, preparation TEXT, description TEXT, parameters TEXT)");
        db.execSQL("CREATE TABLE lab_bookings (id INTEGER PRIMARY KEY AUTOINCREMENT, patient_id INTEGER NOT NULL, "
                + "test_id INTEGER NOT NULL, date TEXT, status TEXT, created_at TEXT, "
                + "FOREIGN KEY(patient_id) REFERENCES patients(id) ON DELETE CASCADE, "
                + "FOREIGN KEY(test_id) REFERENCES lab_tests(id) ON DELETE CASCADE)");
        db.execSQL("CREATE TABLE reports (id INTEGER PRIMARY KEY AUTOINCREMENT, patient_id INTEGER NOT NULL, "
                + "title TEXT, test_name TEXT, date TEXT, file_path TEXT, source TEXT DEFAULT 'LAB', extracted_text TEXT, "
                + "FOREIGN KEY(patient_id) REFERENCES patients(id) ON DELETE CASCADE)");
        db.execSQL("CREATE TABLE notifications (id INTEGER PRIMARY KEY AUTOINCREMENT, user_role TEXT, user_id INTEGER, "
                + "title TEXT, message TEXT, created_at TEXT, is_read INTEGER DEFAULT 0)");
        db.execSQL("CREATE INDEX idx_appt_doctor_date ON appointments(doctor_id, date)");
        db.execSQL("CREATE INDEX idx_appt_patient ON appointments(patient_id)");
        createGoogleIndexes(db);
        createMedicinePhotos(db);
        createProfilePhotos(db);
        SeedData.seed(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Migrate step by step so existing users keep their data.
        if (oldVersion < 2) {
            db.execSQL("ALTER TABLE reports ADD COLUMN source TEXT DEFAULT 'LAB'");
            db.execSQL("ALTER TABLE reports ADD COLUMN extracted_text TEXT");
        }
        if (oldVersion < 3) {
            // v1.2: Google sign-in for patients and doctors
            db.execSQL("ALTER TABLE patients ADD COLUMN google_id TEXT");
            db.execSQL("ALTER TABLE patients ADD COLUMN auth_provider TEXT DEFAULT 'email'");
            db.execSQL("ALTER TABLE doctors ADD COLUMN google_id TEXT");
            db.execSQL("ALTER TABLE doctors ADD COLUMN auth_provider TEXT DEFAULT 'email'");
            createGoogleIndexes(db);
        }
        if (oldVersion < 4) createMedicinePhotos(db);
        if (oldVersion < 5) createProfilePhotos(db);
    }

    private static void createProfilePhotos(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE patient_photos (profile_id INTEGER PRIMARY KEY, image BLOB NOT NULL, "
                + "FOREIGN KEY(profile_id) REFERENCES patients(id) ON DELETE CASCADE)");
        db.execSQL("CREATE TABLE doctor_photos (profile_id INTEGER PRIMARY KEY, image BLOB NOT NULL, "
                + "FOREIGN KEY(profile_id) REFERENCES doctors(id) ON DELETE CASCADE)");
    }

    private static void createMedicinePhotos(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE medicine_photos (medicine_id INTEGER PRIMARY KEY, image BLOB NOT NULL, "
                + "FOREIGN KEY(medicine_id) REFERENCES medicines(id) ON DELETE CASCADE)");
    }

    /** One Google account can be linked to at most one row per table (NULLs are allowed many times). */
    private static void createGoogleIndexes(SQLiteDatabase db) {
        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS idx_patients_google ON patients(google_id)");
        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS idx_doctors_google ON doctors(google_id)");
    }

    // ---------- Shared cursor helpers ----------

    static String str(Cursor c, String column) {
        int i = c.getColumnIndex(column);
        return i < 0 || c.isNull(i) ? "" : c.getString(i);
    }

    static int integer(Cursor c, String column) {
        int i = c.getColumnIndex(column);
        return i < 0 || c.isNull(i) ? 0 : c.getInt(i);
    }

    static long lng(Cursor c, String column) {
        int i = c.getColumnIndex(column);
        return i < 0 || c.isNull(i) ? 0 : c.getLong(i);
    }

    static double dbl(Cursor c, String column) {
        int i = c.getColumnIndex(column);
        return i < 0 || c.isNull(i) ? 0 : c.getDouble(i);
    }

    static void close(Cursor c) {
        if (c != null && !c.isClosed()) c.close();
    }

    /** Runs a single-value COUNT/SUM query. */
    double scalar(String sql, String... args) {
        Cursor c = getReadableDatabase().rawQuery(sql, args);
        try {
            return c.moveToFirst() && !c.isNull(0) ? c.getDouble(0) : 0;
        } finally {
            close(c);
        }
    }

    static Appointment mapAppointment(Cursor c) {
        Appointment a = new Appointment();
        a.id = lng(c, "id");
        a.patientId = lng(c, "patient_id");
        a.doctorId = lng(c, "doctor_id");
        a.date = str(c, "date");
        a.time = str(c, "time");
        a.reason = str(c, "reason");
        a.status = str(c, "status");
        a.doctorName = str(c, "doctor_name");
        a.specialization = str(c, "specialization");
        a.fee = dbl(c, "fee");
        a.patientName = str(c, "patient_name");
        a.patientAge = integer(c, "patient_age");
        a.patientGender = str(c, "patient_gender");
        a.patientPhone = str(c, "patient_phone");
        return a;
    }

    /** Inserts an in-app notification for any role. */
    public long addNotification(String role, long userId, String title, String message) {
        ContentValues v = new ContentValues();
        v.put("user_role", role);
        v.put("user_id", userId);
        v.put("title", title);
        v.put("message", message);
        v.put("created_at", DateUtils.nowStamp());
        v.put("is_read", 0);
        return getWritableDatabase().insert(T_NOTIFICATIONS, null, v);
    }

    static String hash(String password) {
        return PasswordUtils.hash(password);
    }
}
