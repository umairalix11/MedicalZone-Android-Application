package com.medicalzone.app.models;

/** Digital diagnostic report stored as a PDF on the device (table: reports). */
public class Report {
    public long id;
    public long patientId;
    public String title;
    public String testName;
    public String date;
    public String filePath;
}
