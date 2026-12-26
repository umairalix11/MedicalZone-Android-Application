package com.medicalzone.app.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.medicalzone.app.models.CartItem;
import com.medicalzone.app.models.Medicine;
import com.medicalzone.app.utils.Constants;
import com.medicalzone.app.utils.DateUtils;

import java.util.ArrayList;
import java.util.List;

/** Patient storefront: catalogue, cart and transactional checkout. */
public class MedicineManager {
    public static final long CHECKOUT_EMPTY = -1;
    public static final long CHECKOUT_OUT_OF_STOCK = -2;

    private final DBHelperUtils helper;

    public MedicineManager(Context context) {
        helper = DBHelperUtils.getInstance(context);
    }

    public List<Medicine> getMedicines(String category, String query) {
        StringBuilder sql = new StringBuilder("SELECT * FROM medicines WHERE (name LIKE ? OR category LIKE ? OR manufacturer LIKE ?)");
        List<String> args = new ArrayList<>();
        String q = "%" + (query == null ? "" : query.trim()) + "%";
        args.add(q);
        args.add(q);
        args.add(q);
        if (category != null && !category.isEmpty() && !"All".equals(category)) {
            sql.append(" AND category = ?");
            args.add(category);
        }
        sql.append(" ORDER BY (stock = 0) ASC, name ASC");
        return query(sql.toString(), args.toArray(new String[0]));
    }

    public Medicine getById(long id) {
        List<Medicine> list = query("SELECT * FROM medicines WHERE id = ?", new String[]{String.valueOf(id)});
        return list.isEmpty() ? null : list.get(0);
    }

    List<Medicine> query(String sql, String[] args) {
        List<Medicine> list = new ArrayList<>();
        Cursor c = helper.getReadableDatabase().rawQuery(sql, args);
        try {
            while (c.moveToNext()) list.add(map(c));
        } finally {
            DBHelperUtils.close(c);
        }
        return list;
    }

    // ---------- Cart ----------

    /** Adds to the cart without ever exceeding stock. @return false when no more stock is available. */
    public boolean addToCart(long patientId, long medicineId, int quantity) {
        Medicine m = getById(medicineId);
        if (m == null || m.stock <= 0) return false;
        SQLiteDatabase db = helper.getWritableDatabase();
        Cursor c = db.rawQuery("SELECT id, quantity FROM cart WHERE patient_id = ? AND medicine_id = ?",
                new String[]{String.valueOf(patientId), String.valueOf(medicineId)});
        try {
            if (c.moveToFirst()) {
                int newQty = c.getInt(1) + quantity;
                if (newQty > m.stock) return false;
                ContentValues v = new ContentValues();
                v.put("quantity", newQty);
                db.update(DBHelperUtils.T_CART, v, "id = ?", new String[]{String.valueOf(c.getLong(0))});
            } else {
                if (quantity > m.stock) return false;
                ContentValues v = new ContentValues();
                v.put("patient_id", patientId);
                v.put("medicine_id", medicineId);
                v.put("quantity", quantity);
                db.insert(DBHelperUtils.T_CART, null, v);
            }
            return true;
        } finally {
            DBHelperUtils.close(c);
        }
    }

    public List<CartItem> getCart(long patientId) {
        List<CartItem> list = new ArrayList<>();
        Cursor c = helper.getReadableDatabase().rawQuery(
                "SELECT c.id, c.medicine_id, c.quantity, m.name, m.dosage, m.category, m.price, m.stock "
                        + "FROM cart c JOIN medicines m ON m.id = c.medicine_id WHERE c.patient_id = ? ORDER BY c.id",
                new String[]{String.valueOf(patientId)});
        try {
            while (c.moveToNext()) {
                CartItem i = new CartItem();
                i.id = DBHelperUtils.lng(c, "id");
                i.medicineId = DBHelperUtils.lng(c, "medicine_id");
                i.quantity = DBHelperUtils.integer(c, "quantity");
                i.name = DBHelperUtils.str(c, "name");
                i.dosage = DBHelperUtils.str(c, "dosage");
                i.category = DBHelperUtils.str(c, "category");
                i.price = DBHelperUtils.dbl(c, "price");
                i.stock = DBHelperUtils.integer(c, "stock");
                list.add(i);
            }
        } finally {
            DBHelperUtils.close(c);
        }
        return list;
    }

    public void updateCartQuantity(long cartId, int quantity) {
        if (quantity <= 0) {
            removeFromCart(cartId);
            return;
        }
        ContentValues v = new ContentValues();
        v.put("quantity", quantity);
        helper.getWritableDatabase().update(DBHelperUtils.T_CART, v, "id = ?", new String[]{String.valueOf(cartId)});
    }

    public void removeFromCart(long cartId) {
        helper.getWritableDatabase().delete(DBHelperUtils.T_CART, "id = ?", new String[]{String.valueOf(cartId)});
    }

    public int getCartCount(long patientId) {
        return (int) helper.scalar("SELECT SUM(quantity) FROM cart WHERE patient_id = ?", String.valueOf(patientId));
    }

    public int getQuantityInCart(long patientId, long medicineId) {
        return (int) helper.scalar("SELECT quantity FROM cart WHERE patient_id = ? AND medicine_id = ?",
                String.valueOf(patientId), String.valueOf(medicineId));
    }

    public static double deliveryFee(double subtotal) {
        return subtotal >= Constants.FREE_DELIVERY_ABOVE || subtotal == 0 ? 0 : Constants.DELIVERY_FEE;
    }

    /**
     * Places the order in one SQLite transaction: checks stock, deducts it,
     * writes the order and clears the cart. Nothing is saved if any step fails.
     * @return order id, CHECKOUT_EMPTY or CHECKOUT_OUT_OF_STOCK
     */
    public long checkout(long patientId, String address) {
        List<CartItem> cart = getCart(patientId);
        if (cart.isEmpty()) return CHECKOUT_EMPTY;
        SQLiteDatabase db = helper.getWritableDatabase();
        db.beginTransaction();
        try {
            double subtotal = 0;
            int count = 0;
            StringBuilder summary = new StringBuilder();
            for (CartItem item : cart) {
                if (item.quantity > item.stock) return CHECKOUT_OUT_OF_STOCK;
                db.execSQL("UPDATE medicines SET stock = stock - ? WHERE id = ?",
                        new Object[]{item.quantity, item.medicineId});
                subtotal += item.subtotal();
                count += item.quantity;
                if (summary.length() > 0) summary.append(", ");
                summary.append(item.name).append(" × ").append(item.quantity);
            }
            double total = subtotal + deliveryFee(subtotal);
            ContentValues v = new ContentValues();
            v.put("patient_id", patientId);
            v.put("total", total);
            v.put("items_summary", summary.toString());
            v.put("item_count", count);
            v.put("status", "PLACED");
            v.put("address", address);
            v.put("created_at", DateUtils.nowStamp());
            long orderId = db.insert(DBHelperUtils.T_ORDERS, null, v);
            db.delete(DBHelperUtils.T_CART, "patient_id = ?", new String[]{String.valueOf(patientId)});
            db.setTransactionSuccessful();
            return orderId;
        } finally {
            db.endTransaction();
        }
    }

    public byte[] getPhoto(long id) {
        try (Cursor c = helper.getReadableDatabase().rawQuery(
                "SELECT image FROM medicine_photos WHERE medicine_id = ?", new String[]{String.valueOf(id)})) {
            return c.moveToFirst() ? c.getBlob(0) : null;
        }
    }

    static Medicine map(Cursor c) {
        Medicine m = new Medicine();
        m.id = DBHelperUtils.lng(c, "id");
        m.name = DBHelperUtils.str(c, "name");
        m.category = DBHelperUtils.str(c, "category");
        m.dosage = DBHelperUtils.str(c, "dosage");
        m.manufacturer = DBHelperUtils.str(c, "manufacturer");
        m.description = DBHelperUtils.str(c, "description");
        m.price = DBHelperUtils.dbl(c, "price");
        m.stock = DBHelperUtils.integer(c, "stock");
        m.requiresRx = DBHelperUtils.integer(c, "requires_rx") == 1;
        return m;
    }
}
