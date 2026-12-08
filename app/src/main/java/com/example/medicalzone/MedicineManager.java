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
        seedMedicines(db);
    }

    private void seedMedicines(SQLiteDatabase db) {
        insertMed(db, "Paracetamol", 5.99, "500mg", 100, "Pain reliever and fever reducer.");
        insertMed(db, "Amoxicillin", 12.50, "250mg", 50, "Antibiotic for bacterial infections.");
        insertMed(db, "Ibuprofen", 7.25, "200mg", 80, "Anti-inflammatory and pain relief.");
        insertMed(db, "Cetirizine", 4.50, "10mg", 120, "Antihistamine for allergy relief.");
        insertMed(db, "Metformin", 15.00, "850mg", 60, "Diabetes management medication.");
        insertMed(db, "Omeprazole", 14.20, "20mg", 90, "Reduces stomach acid for acid reflux.");
        insertMed(db, "Aspirin", 3.99, "81mg", 150, "Blood thinner and mild pain reliever.");
        insertMed(db, "Azithromycin", 18.50, "500mg", 40, "Broad-spectrum antibiotic.");
        insertMed(db, "Atorvastatin", 22.00, "20mg", 70, "Lowers cholesterol levels.");
        insertMed(db, "Amlodipine", 10.00, "5mg", 85, "Calcium channel blocker for blood pressure.");
        insertMed(db, "Losartan", 11.50, "50mg", 65, "Angiotensin receptor blocker for hypertension.");
        insertMed(db, "Salbutamol Inhaler", 25.00, "100mcg", 30, "Bronchodilator for asthma relief.");
        insertMed(db, "Pantoprazole", 16.00, "40mg", 55, "Proton pump inhibitor for ulcers and reflux.");
        insertMed(db, "Vitamin C", 8.99, "1000mg", 200, "Immune system support supplement.");
        insertMed(db, "Multivitamin", 14.99, "Daily", 110, "Comprehensive daily vitamin supplement.");
        insertMed(db, "Cough Syrup", 6.50, "100ml", 95, "Soothes cough and throat irritation.");
        insertMed(db, "Ibuprofen Gel", 9.20, "50g", 45, "Topical gel for joint and muscle pain.");
        insertMed(db, "Eye Drops", 7.80, "15ml", 80, "Lubricating drops for dry and irritated eyes.");
    }

    private void insertMed(SQLiteDatabase db, String name, double price, String dosage, int stock, String desc) {
        ContentValues v = new ContentValues();
        v.put(COLUMN_NAME, name);
        v.put(COLUMN_PRICE, price);
        v.put(COLUMN_DOSAGE, dosage);
        v.put(COLUMN_STOCK, stock);
        v.put(COLUMN_DESC, desc);
        db.insert(TABLE_MEDICINES, null, v);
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

    public int getMedicineCount() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_MEDICINES, null);
        int count = 0;
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                count = cursor.getInt(0);
            }
            cursor.close();
        }
        return count;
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
