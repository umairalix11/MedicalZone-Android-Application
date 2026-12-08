package com.example.medicalzone;

public class Medicine {
    private long id;
    private String name;
    private double price;
    private String dosage;
    private int stock;
    private String description;

    public Medicine() {}

    public Medicine(long id, String name, double price, String dosage, int stock, String description) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.dosage = dosage;
        this.stock = stock;
        this.description = description;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public String getDosage() { return dosage; }
    public void setDosage(String dosage) { this.dosage = dosage; }

    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
