package com.example.medicalzone;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class MedicineManager extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "medicalzone_medicine.db";
    private static final int DATABASE_VERSION = 1;

    public static final String TABLE_MEDICINES = "medicine";
    public static final String COLUMN_ID = "id";
    public static final String COLUMN_NAME = "name";
    public static final String COLUMN_PRICE = "price";
    public static final String COLUMN_DOSAGE = "dosage";
    public static final String COLUMN_STOCK = "stock";
    public static final String COLUMN_DESC = "description";

    private static final String CREATE_TABLE =
            "CREATE TABLE " + TABLE_MEDICINES + " (" +
                    COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_NAME + " TEXT, " +
                    COLUMN_PRICE + " REAL, " +
                    COLUMN_DOSAGE + " TEXT, " +
                    COLUMN_STOCK + " INTEGER, " +
                    COLUMN_DESC + " TEXT" +
                    ");";

    public MedicineManager(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE);
        // Seed some initial medicines
        ContentValues v1 = new ContentValues();
        v1.put(COLUMN_NAME, "Paracetamol");
        v1.put(COLUMN_PRICE, 5.99);
        v1.put(COLUMN_DOSAGE, "500mg");
        v1.put(COLUMN_STOCK, 100);
        v1.put(COLUMN_DESC, "Pain reliever and fever reducer.");
        db.insert(TABLE_MEDICINES, null, v1);

        ContentValues v2 = new ContentValues();
        v2.put(COLUMN_NAME, "Amoxicillin");
        v2.put(COLUMN_PRICE, 12.50);
        v2.put(COLUMN_DOSAGE, "250mg");
        v2.put(COLUMN_STOCK, 50);
        v2.put(COLUMN_DESC, "Antibiotic for bacterial infections.");
        db.insert(TABLE_MEDICINES, null, v2);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_MEDICINES);
        onCreate(db);
    }

    public long addMedicine(String name, double price, String dosage, int stock, String description) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_NAME, name);
        values.put(COLUMN_PRICE, price);
        values.put(COLUMN_DOSAGE, dosage);
        values.put(COLUMN_STOCK, stock);
        values.put(COLUMN_DESC, description);
        return db.insert(TABLE_MEDICINES, null, values);
    }

    public Cursor getAllMedicines() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.query(TABLE_MEDICINES, null, null, null, null, null, null);
    }

    public Cursor getMedicineById(long id) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.query(TABLE_MEDICINES, null, COLUMN_ID + "=?", new String[]{String.valueOf(id)}, null, null, null);
    }

    public boolean updateMedicine(long id, String name, double price, String dosage, int stock, String description) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_NAME, name);
        values.put(COLUMN_PRICE, price);
        values.put(COLUMN_DOSAGE, dosage);
        values.put(COLUMN_STOCK, stock);
        values.put(COLUMN_DESC, description);
        int rows = db.update(TABLE_MEDICINES, values, COLUMN_ID + "=?", new String[]{String.valueOf(id)});
        return rows > 0;
    }

    public boolean deleteMedicine(long id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.delete(TABLE_MEDICINES, COLUMN_ID + "=?", new String[]{String.valueOf(id)});
        return rows > 0;
    }
}
