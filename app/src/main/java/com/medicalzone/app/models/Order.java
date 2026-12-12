package com.medicalzone.app.models;

/** Completed pharmacy checkout (table: orders). */
public class Order {
    public long id;
    public double total;
    public String summary;
    public int itemCount;
    public String status;
    public String address;
    public String createdAt;
}
