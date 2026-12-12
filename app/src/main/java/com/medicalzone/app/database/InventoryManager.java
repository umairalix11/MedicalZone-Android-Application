package com.medicalzone.app.database;

import android.content.ContentValues;
import android.content.Context;

import com.medicalzone.app.models.Medicine;

import java.util.List;

/** Administrator stock control: add, update, restock and delete medicines. */
public class InventoryManager {
    private final DBHelperUtils helper;
    private final MedicineManager medicines;

    public InventoryManager(Context context) {
        helper = DBHelperUtils.getInstance(context);
        medicines = new MedicineManager(context);
    }

    public long add(Medicine m) {
        return helper.getWritableDatabase().insert(DBHelperUtils.T_MEDICINES, null, values(m));
    }

    public boolean update(Medicine m) {
        return helper.getWritableDatabase().update(DBHelperUtils.T_MEDICINES, values(m), "id = ?",
                new String[]{String.valueOf(m.id)}) > 0;
    }

    public boolean restock(long id, int amount) {
        helper.getWritableDatabase().execSQL("UPDATE medicines SET stock = stock + ? WHERE id = ?",
                new Object[]{amount, id});
        return true;
    }

    public boolean delete(long id) {
        return helper.getWritableDatabase().delete(DBHelperUtils.T_MEDICINES, "id = ?",
                new String[]{String.valueOf(id)}) > 0;
    }

    public Medicine getById(long id) {
        return medicines.getById(id);
    }

    public List<Medicine> getAll(String query, boolean lowStockOnly) {
        String q = "%" + (query == null ? "" : query.trim()) + "%";
        String sql = "SELECT * FROM medicines WHERE (name LIKE ? OR category LIKE ? OR manufacturer LIKE ?)"
                + (lowStockOnly ? " AND stock <= " + Medicine.LOW_STOCK_THRESHOLD : "")
                + " ORDER BY stock ASC, name ASC";
        return medicines.query(sql, new String[]{q, q, q});
    }

    public List<Medicine> getLowStock(int limit) {
        return medicines.query("SELECT * FROM medicines WHERE stock <= ? ORDER BY stock ASC LIMIT " + limit,
                new String[]{String.valueOf(Medicine.LOW_STOCK_THRESHOLD)});
    }

    private static ContentValues values(Medicine m) {
        ContentValues v = new ContentValues();
        v.put("name", m.name);
        v.put("category", m.category);
        v.put("dosage", m.dosage);
        v.put("manufacturer", m.manufacturer);
        v.put("price", m.price);
        v.put("stock", m.stock);
        v.put("description", m.description);
        v.put("requires_rx", m.requiresRx ? 1 : 0);
        return v;
    }
}
