package com.medicalzone.app.models;

/** Pharmacy product (table: medicines). */
public class Medicine {
    public static final int LOW_STOCK_THRESHOLD = 10;

    public long id;
    public String name;
    public String category;
    public String dosage;
    public String manufacturer;
    public String description;
    public double price;
    public int stock;
    public boolean requiresRx;

    public boolean isOutOfStock() { return stock <= 0; }

    public boolean isLowStock() { return stock > 0 && stock <= LOW_STOCK_THRESHOLD; }
}
