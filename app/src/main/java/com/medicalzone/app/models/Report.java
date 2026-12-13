package com.medicalzone.app.models;

/** Digital diagnostic report stored as a PDF on the device (table: reports). */
public class Report {
    public long id;
    public long patientId;
    public String title;
    public String testName;
    public String date;
    public String filePath;
    /** "LAB" for tests booked in the app, "SCAN" for digitised paper reports. */
    public String source;
    /** Raw OCR text for scanned reports. */
    public String extractedText;

    public static final String SOURCE_LAB = "LAB";
    public static final String SOURCE_SCAN = "SCAN";

    public boolean isScanned() {
        return SOURCE_SCAN.equals(source);
    }
}
