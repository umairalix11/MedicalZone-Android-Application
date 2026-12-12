package com.medicalzone.app.models;

/** Physician entity (table: doctors). */
public class Doctor {
    public long id;
    public String name;
    public String email;
    public String phone;
    public String specialization;
    public String qualification;
    public int experience;
    public double fee;
    public String hospital;
    public String about;
    public float rating;
    public boolean verified;

    public boolean isProfileComplete() {
        return qualification != null && !qualification.isEmpty() && fee > 0;
    }

    /** Always shows the "Dr." prefix exactly once. */
    public String displayName() {
        if (name == null) return "Doctor";
        String n = name.trim();
        return n.toLowerCase().startsWith("dr") ? n : "Dr. " + n;
    }
}
