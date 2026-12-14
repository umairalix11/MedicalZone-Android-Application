package com.medicalzone.app.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.medicalzone.app.models.Appointment;
import com.medicalzone.app.models.Order;
import com.medicalzone.app.models.Patient;
import com.medicalzone.app.utils.DateUtils;
import com.medicalzone.app.utils.PasswordUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Patient credentials, medical profile, appointments and order history. */
public class PatientDBHelper {
    private final DBHelperUtils helper;

    public PatientDBHelper(Context context) {
        helper = DBHelperUtils.getInstance(context);
    }

    // ---------- Accounts ----------

    public boolean emailExists(String email) {
        Cursor c = helper.getReadableDatabase().rawQuery(
                "SELECT id FROM patients WHERE email = ?", new String[]{normalize(email)});
        try {
            return c.moveToFirst();
        } finally {
            DBHelperUtils.close(c);
        }
    }

    /** @return new patient id, or -1 if the email is already registered. */
    public long register(String name, String email, String phone, String password) {
        if (emailExists(email)) return -1;
        ContentValues v = new ContentValues();
        v.put("name", name);
        v.put("email", normalize(email));
        v.put("phone", phone);
        v.put("password", PasswordUtils.hash(password));
        v.put("created_at", DateUtils.nowStamp());
        return helper.getWritableDatabase().insert(DBHelperUtils.T_PATIENTS, null, v);
    }

    public Patient login(String email, String password) {
        Cursor c = helper.getReadableDatabase().rawQuery(
                "SELECT * FROM patients WHERE email = ?", new String[]{normalize(email)});
        try {
            if (c.moveToFirst() && PasswordUtils.verify(password, DBHelperUtils.str(c, "password"))) {
                return map(c);
            }
            return null;
        } finally {
            DBHelperUtils.close(c);
        }
    }

    // ---------- Google sign-in ----------

    /** Signs in, links, or registers a patient with a Google account. */
    public GoogleSignInResult signInWithGoogle(String googleId, String email, String name, boolean emailVerified) {
        return GoogleAccountLinker.signIn(helper, DBHelperUtils.T_PATIENTS, DBHelperUtils.T_DOCTORS, "doctor",
                googleId, email, name, emailVerified, null);
    }

    /** True when this email belongs to an account that was created with Google only (no password). */
    public boolean isGoogleOnly(String email) {
        return GoogleAccountLinker.PROVIDER_GOOGLE.equals(
                GoogleAccountLinker.providerFor(helper, DBHelperUtils.T_PATIENTS, email));
    }

    public Patient getById(long id) {
        Cursor c = helper.getReadableDatabase().rawQuery(
                "SELECT * FROM patients WHERE id = ?", new String[]{String.valueOf(id)});
        try {
            return c.moveToFirst() ? map(c) : null;
        } finally {
            DBHelperUtils.close(c);
        }
    }

    public boolean updateProfile(Patient p) {
        ContentValues v = new ContentValues();
        v.put("name", p.name);
        v.put("phone", p.phone);
        v.put("age", p.age);
        v.put("gender", p.gender);
        v.put("blood_group", p.bloodGroup);
        v.put("address", p.address);
        v.put("allergies", p.allergies);
        return helper.getWritableDatabase().update(DBHelperUtils.T_PATIENTS, v, "id = ?",
                new String[]{String.valueOf(p.id)}) > 0;
    }

    public List<Patient> getAll(String query) {
        List<Patient> list = new ArrayList<>();
        String q = "%" + (query == null ? "" : query.trim()) + "%";
        Cursor c = helper.getReadableDatabase().rawQuery(
                "SELECT p.*, (SELECT COUNT(*) FROM appointments a WHERE a.patient_id = p.id) AS visits "
                        + "FROM patients p WHERE p.name LIKE ? OR p.email LIKE ? OR p.phone LIKE ? ORDER BY p.name",
                new String[]{q, q, q});
        try {
            while (c.moveToNext()) {
                Patient p = map(c);
                p.visits = DBHelperUtils.integer(c, "visits");
                list.add(p);
            }
        } finally {
            DBHelperUtils.close(c);
        }
        return list;
    }

    /** Removes a patient; appointments, cart, orders and reports cascade. */
    public boolean delete(long id) {
        SQLiteDatabase db = helper.getWritableDatabase();
        db.delete(DBHelperUtils.T_NOTIFICATIONS, "user_role = 'patient' AND user_id = ?", new String[]{String.valueOf(id)});
        return db.delete(DBHelperUtils.T_PATIENTS, "id = ?", new String[]{String.valueOf(id)}) > 0;
    }

    public int count() {
        return (int) helper.scalar("SELECT COUNT(*) FROM patients");
    }

    // ---------- Appointments ----------

    /** @return appointment id, or -1 if the slot was taken in the meantime. */
    public long bookAppointment(long patientId, long doctorId, String date, String time, String reason) {
        SQLiteDatabase db = helper.getWritableDatabase();
        db.beginTransaction();
        try {
            Cursor c = db.rawQuery("SELECT id FROM appointments WHERE doctor_id = ? AND date = ? AND time = ? "
                            + "AND status IN ('PENDING','CONFIRMED')",
                    new String[]{String.valueOf(doctorId), date, time});
            boolean taken;
            try {
                taken = c.moveToFirst();
            } finally {
                DBHelperUtils.close(c);
            }
            if (taken) return -1;
            ContentValues v = new ContentValues();
            v.put("patient_id", patientId);
            v.put("doctor_id", doctorId);
            v.put("date", date);
            v.put("time", time);
            v.put("reason", reason);
            v.put("status", Appointment.PENDING);
            v.put("created_at", DateUtils.nowStamp());
            long id = db.insert(DBHelperUtils.T_APPOINTMENTS, null, v);
            db.setTransactionSuccessful();
            return id;
        } finally {
            db.endTransaction();
        }
    }

    public List<Appointment> getAppointments(long patientId, boolean upcoming) {
        String today = DateUtils.today();
        String where = upcoming
                ? "WHERE a.patient_id = ? AND a.status IN ('PENDING','CONFIRMED') AND a.date >= ? ORDER BY a.date ASC, a.time ASC"
                : "WHERE a.patient_id = ? AND (a.status IN ('COMPLETED','CANCELLED') OR a.date < ?) ORDER BY a.date DESC, a.time DESC";
        List<Appointment> list = new ArrayList<>();
        Cursor c = helper.getReadableDatabase().rawQuery(DBHelperUtils.APPOINTMENT_SELECT + where,
                new String[]{String.valueOf(patientId), today});
        try {
            while (c.moveToNext()) list.add(DBHelperUtils.mapAppointment(c));
        } finally {
            DBHelperUtils.close(c);
        }
        return list;
    }

    public Appointment getNextAppointment(long patientId) {
        List<Appointment> upcoming = getAppointments(patientId, true);
        return upcoming.isEmpty() ? null : upcoming.get(0);
    }

    public boolean cancelAppointment(long appointmentId) {
        ContentValues v = new ContentValues();
        v.put("status", Appointment.CANCELLED);
        return helper.getWritableDatabase().update(DBHelperUtils.T_APPOINTMENTS, v, "id = ?",
                new String[]{String.valueOf(appointmentId)}) > 0;
    }

    // ---------- Orders ----------

    public List<Order> getOrders(long patientId) {
        List<Order> list = new ArrayList<>();
        Cursor c = helper.getReadableDatabase().rawQuery(
                "SELECT * FROM orders WHERE patient_id = ? ORDER BY id DESC", new String[]{String.valueOf(patientId)});
        try {
            while (c.moveToNext()) {
                Order o = new Order();
                o.id = DBHelperUtils.lng(c, "id");
                o.total = DBHelperUtils.dbl(c, "total");
                o.summary = DBHelperUtils.str(c, "items_summary");
                o.itemCount = DBHelperUtils.integer(c, "item_count");
                o.status = DBHelperUtils.str(c, "status");
                o.address = DBHelperUtils.str(c, "address");
                o.createdAt = DBHelperUtils.str(c, "created_at");
                list.add(o);
            }
        } finally {
            DBHelperUtils.close(c);
        }
        return list;
    }

    static Patient map(Cursor c) {
        Patient p = new Patient();
        p.id = DBHelperUtils.lng(c, "id");
        p.name = DBHelperUtils.str(c, "name");
        p.email = DBHelperUtils.str(c, "email");
        p.phone = DBHelperUtils.str(c, "phone");
        p.age = DBHelperUtils.integer(c, "age");
        p.gender = DBHelperUtils.str(c, "gender");
        p.bloodGroup = DBHelperUtils.str(c, "blood_group");
        p.address = DBHelperUtils.str(c, "address");
        p.allergies = DBHelperUtils.str(c, "allergies");
        p.createdAt = DBHelperUtils.str(c, "created_at");
        return p;
    }

    private static String normalize(String email) {
        return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
    }
}
