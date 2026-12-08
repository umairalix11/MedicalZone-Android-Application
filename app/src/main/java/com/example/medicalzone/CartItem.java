package com.example.medicalzone;

public class CartItem {
    private long id;
    private long medicineId;
    private int quantity;
    private long userId;

    public CartItem() {}

    public CartItem(long id, long medicineId, int quantity, long userId) {
        this.id = id;
        this.medicineId = medicineId;
        this.quantity = quantity;
        this.userId = userId;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getMedicineId() { return medicineId; }
    public void setMedicineId(long medicineId) { this.medicineId = medicineId; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public long getUserId() { return userId; }
    public void setUserId(long userId) { this.userId = userId; }
}
