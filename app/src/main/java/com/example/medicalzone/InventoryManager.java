package com.example.medicalzone;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

public class InventoryManager {
    private final MedicineManager medicineManager;

    public InventoryManager(Context context) {
        this.medicineManager = new MedicineManager(context);
    }

    public boolean updateStock(long medicineId, int newStock) {
        SQLiteDatabase db = medicineManager.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(MedicineManager.COLUMN_STOCK, newStock);
        int rows = db.update(MedicineManager.TABLE_MEDICINES, values, MedicineManager.COLUMN_ID + "=?", new String[]{String.valueOf(medicineId)});
        return rows > 0;
    }

    public int getStock(long medicineId) {
        Cursor cursor = medicineManager.getMedicineById(medicineId);
        if (cursor != null && cursor.moveToFirst()) {
            int stockIdx = cursor.getColumnIndex(MedicineManager.COLUMN_STOCK);
            int stock = stockIdx != -1 ? cursor.getInt(stockIdx) : 0;
            cursor.close();
            return stock;
        }
        if (cursor != null) cursor.close();
        return 0;
    }

    public boolean reduceStock(long medicineId, int quantity) {
        int currentStock = getStock(medicineId);
        if (currentStock >= quantity) {
            return updateStock(medicineId, currentStock - quantity);
        }
        return false;
    }

    public Cursor getLowStockMedicines(int threshold) {
        SQLiteDatabase db = medicineManager.getReadableDatabase();
        return db.query(MedicineManager.TABLE_MEDICINES, null,
                MedicineManager.COLUMN_STOCK + " <= ?",
                new String[]{String.valueOf(threshold)}, null, null, null);
    }

    public void close() {
        if (medicineManager != null) {
            medicineManager.close();
        }
    }
}
