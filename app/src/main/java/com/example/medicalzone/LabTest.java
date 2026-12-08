package com.example.medicalzone;

public class LabTest {
    private long id;
    private String testName;
    private String description;
    private double price;

    public LabTest() {}

    public LabTest(long id, String testName, String description, double price) {
        this.id = id;
        this.testName = testName;
        this.description = description;
        this.price = price;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getTestName() { return testName; }
    public void setTestName(String testName) { this.testName = testName; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
}
