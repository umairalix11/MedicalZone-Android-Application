package com.medicalzone.app.models;

/** Row of the shopping cart joined with the medicine it points to. */
public class CartItem {
    public long id;
    public long medicineId;
    public String name;
    public String dosage;
    public String category;
    public double price;
    public int quantity;
    public int stock;

    public double subtotal() { return price * quantity; }
}
