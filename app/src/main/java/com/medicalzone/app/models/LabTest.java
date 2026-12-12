package com.medicalzone.app.models;

/** Diagnostic laboratory test (table: lab_tests). */
public class LabTest {
    public long id;
    public String name;
    public String category;
    public double price;
    public String duration;
    public boolean fasting;
    public String preparation;
    public String description;
    /**
     * Parameters encoded as "Name|Result|Unit|Reference;Name|Result|Unit|Reference".
     * Used to render the demo PDF report.
     */
    public String parameters;

    public String[] parameterNames() {
        if (parameters == null || parameters.isEmpty()) return new String[0];
        String[] rows = parameters.split(";");
        String[] names = new String[rows.length];
        for (int i = 0; i < rows.length; i++) names[i] = rows[i].split("\\|")[0];
        return names;
    }
}
