package com.medicalzone.app.models;

/** Patient profile entity (table: patients). */
public class Patient {
    public long id;
    public String name;
    public String email;
    public String phone;
    public int age;
    public String gender;
    public String bloodGroup;
    public String address;
    public String allergies;
    public String createdAt;
    /** Number of visits with a specific doctor (filled by doctor-side queries). */
    public int visits;

    public boolean isProfileComplete() {
        return age > 0 && gender != null && !gender.isEmpty();
    }

    public String firstName() {
        if (name == null || name.trim().isEmpty()) return "there";
        return name.trim().split("\\s+")[0];
    }
}
