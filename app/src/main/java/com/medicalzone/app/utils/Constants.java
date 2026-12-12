package com.medicalzone.app.utils;

/** Shared lookup values and intent extra keys. */
public final class Constants {
    private Constants() { }

    public static final String EXTRA_ID = "extra_id";
    public static final String EXTRA_FIRST_TIME = "extra_first_time";
    public static final String EXTRA_TITLE = "extra_title";
    public static final String EXTRA_PATH = "extra_path";
    public static final String EXTRA_SPECIALIZATION = "extra_specialization";
    public static final String EXTRA_QUERY = "extra_query";

    public static final String[] SPECIALIZATIONS = {
            "General Physician", "Cardiologist", "Dermatologist", "Pediatrician",
            "Gynecologist", "Orthopedic Surgeon", "Neurologist", "ENT Specialist",
            "Dentist", "Psychiatrist"
    };

    public static final String[] BLOOD_GROUPS = {"A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"};

    public static final String[] GENDERS = {"Male", "Female", "Other"};

    /** Consultation slots in 24h format. */
    public static final String[] TIME_SLOTS = {
            "09:00", "09:30", "10:00", "10:30", "11:00", "11:30", "12:00",
            "14:00", "14:30", "15:00", "15:30", "16:00", "16:30", "17:00"
    };

    public static final String[] MEDICINE_CATEGORIES = {
            "Pain Relief", "Antibiotics", "Gastro", "Allergy", "Vitamins",
            "Diabetes", "Cardiac", "Respiratory", "First Aid"
    };

    public static final double DELIVERY_FEE = 150;
    public static final double FREE_DELIVERY_ABOVE = 2000;
}
