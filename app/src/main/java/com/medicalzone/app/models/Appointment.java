package com.medicalzone.app.models;

/** Consultation booking (table: appointments) joined with doctor and patient names. */
public class Appointment {
    public static final String PENDING = "PENDING";
    public static final String CONFIRMED = "CONFIRMED";
    public static final String COMPLETED = "COMPLETED";
    public static final String CANCELLED = "CANCELLED";

    public long id;
    public long patientId;
    public long doctorId;
    /** yyyy-MM-dd */
    public String date;
    /** HH:mm (24h) */
    public String time;
    public String reason;
    public String status;

    public String doctorName;
    public String specialization;
    public double fee;
    public String patientName;
    public int patientAge;
    public String patientGender;
    public String patientPhone;

    public boolean isActive() {
        return PENDING.equals(status) || CONFIRMED.equals(status);
    }
}
