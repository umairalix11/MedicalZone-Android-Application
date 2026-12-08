package com.example.medicalzone;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class CartDBHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "medicalzone_cart.db";
    private static final int DATABASE_VERSION = 1;

    public static final String TABLE_CART = "cart_items";
    public static final String COLUMN_ID = "id";
    public static final String COLUMN_USER_ID = "user_id";
    public static final String COLUMN_MEDICINE_ID = "medicine_id";
    public static final String COLUMN_QUANTITY = "quantity";

    private static final String CREATE_TABLE =
            "CREATE TABLE " + TABLE_CART + " (" +
                    COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_USER_ID + " INTEGER, " +
                    COLUMN_MEDICINE_ID + " INTEGER, " +
                    COLUMN_QUANTITY + " INTEGER" +
                    ");";

    public CartDBHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CART);
        onCreate(db);
    }

    public boolean addToCart(long userId, long medicineId, int quantity) {
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.query(TABLE_CART, null,
                COLUMN_USER_ID + "=? AND " + COLUMN_MEDICINE_ID + "=?",
                new String[]{String.valueOf(userId), String.valueOf(medicineId)}, null, null, null);
        if (cursor != null && cursor.moveToFirst()) {
            int idIdx = cursor.getColumnIndex(COLUMN_ID);
            int qtyIdx = cursor.getColumnIndex(COLUMN_QUANTITY);
            long cartId = idIdx != -1 ? cursor.getLong(idIdx) : -1;
            int existingQty = qtyIdx != -1 ? cursor.getInt(qtyIdx) : 0;
            cursor.close();

            ContentValues values = new ContentValues();
            values.put(COLUMN_QUANTITY, existingQty + quantity);
            int rows = db.update(TABLE_CART, values, COLUMN_ID + "=?", new String[]{String.valueOf(cartId)});
            return rows > 0;
        } else {
            if (cursor != null) cursor.close();
            ContentValues values = new ContentValues();
            values.put(COLUMN_USER_ID, userId);
            values.put(COLUMN_MEDICINE_ID, medicineId);
            values.put(COLUMN_QUANTITY, quantity);
            long id = db.insert(TABLE_CART, null, values);
            return id != -1;
        }
    }

    public Cursor getCartItemsForUser(long userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.query(TABLE_CART, null,
                COLUMN_USER_ID + "=?",
                new String[]{String.valueOf(userId)}, null, null, null);
    }

    public boolean updateQuantity(long cartId, int quantity) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_QUANTITY, quantity);
        int rows = db.update(TABLE_CART, values, COLUMN_ID + "=?", new String[]{String.valueOf(cartId)});
        return rows > 0;
    }

    public boolean removeFromCart(long cartId) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.delete(TABLE_CART, COLUMN_ID + "=?", new String[]{String.valueOf(cartId)});
        return rows > 0;
    }

    public void clearCart(long userId) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_CART, COLUMN_USER_ID + "=?", new String[]{String.valueOf(userId)});
    }
}
