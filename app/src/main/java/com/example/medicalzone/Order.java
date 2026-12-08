package com.example.medicalzone;

public class Order {
    private long id;
    private long patientId;
    private String itemsSummary;
    private double totalPrice;
    private String status; // "PENDING", "DELIVERED", "CANCELLED"
    private String date;

    public Order() {}

    public Order(long id, long patientId, String itemsSummary, double totalPrice, String status, String date) {
        this.id = id;
        this.patientId = patientId;
        this.itemsSummary = itemsSummary;
        this.totalPrice = totalPrice;
        this.status = status;
        this.date = date;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getPatientId() { return patientId; }
    public void setPatientId(long patientId) { this.patientId = patientId; }

    public String getItemsSummary() { return itemsSummary; }
    public void setItemsSummary(String itemsSummary) { this.itemsSummary = itemsSummary; }

    public double getTotalPrice() { return totalPrice; }
    public void setTotalPrice(double totalPrice) { this.totalPrice = totalPrice; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
}
