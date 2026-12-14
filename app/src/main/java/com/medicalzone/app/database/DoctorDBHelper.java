package com.medicalzone.app.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;

import com.medicalzone.app.models.Appointment;
import com.medicalzone.app.models.Doctor;
import com.medicalzone.app.models.Patient;
import com.medicalzone.app.utils.DateUtils;
import com.medicalzone.app.utils.PasswordUtils;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** Physician records, specializations, availability and doctor–patient appointment mapping. */
public class DoctorDBHelper {
    private final DBHelperUtils helper;

    public DoctorDBHelper(Context context) {
        helper = DBHelperUtils.getInstance(context);
    }

    // ---------- Accounts ----------

    public boolean emailExists(String email) {
        Cursor c = helper.getReadableDatabase().rawQuery("SELECT id FROM doctors WHERE email = ?",
                new String[]{normalize(email)});
        try {
            return c.moveToFirst();
        } finally {
            DBHelperUtils.close(c);
        }
    }

    /** Self-registration. New doctors start unverified until an admin approves them. */
    public long register(String name, String email, String phone, String password, String specialization) {
        if (emailExists(email)) return -1;
        ContentValues v = new ContentValues();
        v.put("name", name);
        v.put("email", normalize(email));
        v.put("phone", phone);
        v.put("password", PasswordUtils.hash(password));
        v.put("specialization", specialization);
        v.put("verified", 0);
        v.put("rating", 4.5f);
        v.put("created_at", DateUtils.nowStamp());
        return helper.getWritableDatabase().insert(DBHelperUtils.T_DOCTORS, null, v);
    }

    /** Admin onboarding: account is created already verified. */
    public long insertByAdmin(Doctor d, String password) {
        if (emailExists(d.email)) return -1;
        ContentValues v = values(d);
        v.put("email", normalize(d.email));
        v.put("password", PasswordUtils.hash(password));
        v.put("verified", 1);
        v.put("rating", 4.5f);
        v.put("created_at", DateUtils.nowStamp());
        return helper.getWritableDatabase().insert(DBHelperUtils.T_DOCTORS, null, v);
    }

    public Doctor login(String email, String password) {
        Cursor c = helper.getReadableDatabase().rawQuery("SELECT * FROM doctors WHERE email = ?",
                new String[]{normalize(email)});
        try {
            if (c.moveToFirst() && PasswordUtils.verify(password, DBHelperUtils.str(c, "password"))) return map(c);
            return null;
        } finally {
            DBHelperUtils.close(c);
        }
    }

    // ---------- Google sign-in ----------

    /** Signs in, links, or registers a doctor with Google. New Google doctors start unverified. */
    public GoogleSignInResult signInWithGoogle(String googleId, String email, String name, boolean emailVerified) {
        ContentValues extras = new ContentValues();
        extras.put("specialization", "");
        extras.put("verified", 0);
        extras.put("rating", 4.5f);
        return GoogleAccountLinker.signIn(helper, DBHelperUtils.T_DOCTORS, DBHelperUtils.T_PATIENTS, "patient",
                googleId, email, name, emailVerified, extras);
    }

    /** True when this email belongs to an account that was created with Google only (no password). */
    public boolean isGoogleOnly(String email) {
        return GoogleAccountLinker.PROVIDER_GOOGLE.equals(
                GoogleAccountLinker.providerFor(helper, DBHelperUtils.T_DOCTORS, email));
    }

    public Doctor getById(long id) {
        Cursor c = helper.getReadableDatabase().rawQuery("SELECT * FROM doctors WHERE id = ?",
                new String[]{String.valueOf(id)});
        try {
            return c.moveToFirst() ? map(c) : null;
        } finally {
            DBHelperUtils.close(c);
        }
    }

    public boolean update(Doctor d) {
        return helper.getWritableDatabase().update(DBHelperUtils.T_DOCTORS, values(d), "id = ?",
                new String[]{String.valueOf(d.id)}) > 0;
    }

    public boolean setVerified(long id, boolean verified) {
        ContentValues v = new ContentValues();
        v.put("verified", verified ? 1 : 0);
        return helper.getWritableDatabase().update(DBHelperUtils.T_DOCTORS, v, "id = ?",
                new String[]{String.valueOf(id)}) > 0;
    }

    public boolean delete(long id) {
        helper.getWritableDatabase().delete(DBHelperUtils.T_NOTIFICATIONS, "user_role = 'doctor' AND user_id = ?",
                new String[]{String.valueOf(id)});
        return helper.getWritableDatabase().delete(DBHelperUtils.T_DOCTORS, "id = ?",
                new String[]{String.valueOf(id)}) > 0;
    }

    /**
     * Directory query.
     * @param specialization null or "All" for every specialty
     * @param verifiedOnly   true for the patient-facing directory
     */
    public List<Doctor> getDoctors(String specialization, String query, boolean verifiedOnly) {
        StringBuilder sql = new StringBuilder("SELECT * FROM doctors WHERE (name LIKE ? OR specialization LIKE ? OR hospital LIKE ?)");
        List<String> args = new ArrayList<>();
        String q = "%" + (query == null ? "" : query.trim()) + "%";
        args.add(q);
        args.add(q);
        args.add(q);
        if (specialization != null && !specialization.isEmpty() && !"All".equals(specialization)) {
            sql.append(" AND specialization = ?");
            args.add(specialization);
        }
        if (verifiedOnly) sql.append(" AND verified = 1");
        sql.append(" ORDER BY rating DESC, name ASC");
        List<Doctor> list = new ArrayList<>();
        Cursor c = helper.getReadableDatabase().rawQuery(sql.toString(), args.toArray(new String[0]));
        try {
            while (c.moveToNext()) list.add(map(c));
        } finally {
            DBHelperUtils.close(c);
        }
        return list;
    }

    public List<Doctor> getByVerification(boolean verified) {
        List<Doctor> list = new ArrayList<>();
        Cursor c = helper.getReadableDatabase().rawQuery("SELECT * FROM doctors WHERE verified = ? ORDER BY name",
                new String[]{verified ? "1" : "0"});
        try {
            while (c.moveToNext()) list.add(map(c));
        } finally {
            DBHelperUtils.close(c);
        }
        return list;
    }

    public int count(boolean verifiedOnly) {
        return (int) helper.scalar("SELECT COUNT(*) FROM doctors" + (verifiedOnly ? " WHERE verified = 1" : ""));
    }

    public int countPending() {
        return (int) helper.scalar("SELECT COUNT(*) FROM doctors WHERE verified = 0");
    }

    // ---------- Availability & appointments ----------

    /** Time slots already taken (pending or confirmed) for a doctor on a date. */
    public Set<String> getBookedSlots(long doctorId, String date) {
        Set<String> slots = new HashSet<>();
        Cursor c = helper.getReadableDatabase().rawQuery(
                "SELECT time FROM appointments WHERE doctor_id = ? AND date = ? AND status IN ('PENDING','CONFIRMED')",
                new String[]{String.valueOf(doctorId), date});
        try {
            while (c.moveToNext()) slots.add(c.getString(0));
        } finally {
            DBHelperUtils.close(c);
        }
        return slots;
    }

    public List<Appointment> getAppointments(long doctorId, String status) {
        String order = Appointment.COMPLETED.equals(status) || Appointment.CANCELLED.equals(status)
                ? " ORDER BY a.date DESC, a.time DESC" : " ORDER BY a.date ASC, a.time ASC";
        List<Appointment> list = new ArrayList<>();
        Cursor c = helper.getReadableDatabase().rawQuery(
                DBHelperUtils.APPOINTMENT_SELECT + "WHERE a.doctor_id = ? AND a.status = ?" + order,
                new String[]{String.valueOf(doctorId), status});
        try {
            while (c.moveToNext()) list.add(DBHelperUtils.mapAppointment(c));
        } finally {
            DBHelperUtils.close(c);
        }
        return list;
    }

    public Appointment getAppointment(long appointmentId) {
        Cursor c = helper.getReadableDatabase().rawQuery(DBHelperUtils.APPOINTMENT_SELECT + "WHERE a.id = ?",
                new String[]{String.valueOf(appointmentId)});
        try {
            return c.moveToFirst() ? DBHelperUtils.mapAppointment(c) : null;
        } finally {
            DBHelperUtils.close(c);
        }
    }

    public boolean updateAppointmentStatus(long appointmentId, String status) {
        ContentValues v = new ContentValues();
        v.put("status", status);
        return helper.getWritableDatabase().update(DBHelperUtils.T_APPOINTMENTS, v, "id = ?",
                new String[]{String.valueOf(appointmentId)}) > 0;
    }

    public int countAppointments(long doctorId, String status) {
        return (int) helper.scalar("SELECT COUNT(*) FROM appointments WHERE doctor_id = ? AND status = ?",
                String.valueOf(doctorId), status);
    }

    public int countToday(long doctorId) {
        return (int) helper.scalar("SELECT COUNT(*) FROM appointments WHERE doctor_id = ? AND date = ? "
                + "AND status IN ('PENDING','CONFIRMED')", String.valueOf(doctorId), DateUtils.today());
    }

    /** Distinct patients who booked this doctor, with visit counts. */
    public List<Patient> getPatients(long doctorId) {
        List<Patient> list = new ArrayList<>();
        Cursor c = helper.getReadableDatabase().rawQuery(
                "SELECT p.*, COUNT(a.id) AS visits FROM patients p JOIN appointments a ON a.patient_id = p.id "
                        + "WHERE a.doctor_id = ? AND a.status != 'CANCELLED' GROUP BY p.id ORDER BY MAX(a.date) DESC",
                new String[]{String.valueOf(doctorId)});
        try {
            while (c.moveToNext()) {
                Patient p = PatientDBHelper.map(c);
                p.visits = DBHelperUtils.integer(c, "visits");
                list.add(p);
            }
        } finally {
            DBHelperUtils.close(c);
        }
        return list;
    }

    private static ContentValues values(Doctor d) {
        ContentValues v = new ContentValues();
        v.put("name", d.name);
        v.put("phone", d.phone);
        v.put("specialization", d.specialization);
        v.put("qualification", d.qualification);
        v.put("experience", d.experience);
        v.put("fee", d.fee);
        v.put("hospital", d.hospital);
        v.put("about", d.about);
        return v;
    }

    static Doctor map(Cursor c) {
        Doctor d = new Doctor();
        d.id = DBHelperUtils.lng(c, "id");
        d.name = DBHelperUtils.str(c, "name");
        d.email = DBHelperUtils.str(c, "email");
        d.phone = DBHelperUtils.str(c, "phone");
        d.specialization = DBHelperUtils.str(c, "specialization");
        d.qualification = DBHelperUtils.str(c, "qualification");
        d.experience = DBHelperUtils.integer(c, "experience");
        d.fee = DBHelperUtils.dbl(c, "fee");
        d.hospital = DBHelperUtils.str(c, "hospital");
        d.about = DBHelperUtils.str(c, "about");
        d.rating = (float) DBHelperUtils.dbl(c, "rating");
        d.verified = DBHelperUtils.integer(c, "verified") == 1;
        return d;
    }

    private static String normalize(String email) {
        return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
    }
}
