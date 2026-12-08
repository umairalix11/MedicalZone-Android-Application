package com.example.medicalzone;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class LabTestManager extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "medicalzone_lab_tests.db";
    private static final int DATABASE_VERSION = 1;

    public static final String TABLE_TESTS = "lab_tests";
    public static final String COLUMN_ID = "id";
    public static final String COLUMN_NAME = "test_name";
    public static final String COLUMN_DESC = "description";
    public static final String COLUMN_PREP = "preparation";
    public static final String COLUMN_PRICE = "price";

    private static final String CREATE_TABLE =
            "CREATE TABLE " + TABLE_TESTS + " (" +
                    COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_NAME + " TEXT, " +
                    COLUMN_DESC + " TEXT, " +
                    COLUMN_PREP + " TEXT, " +
                    COLUMN_PRICE + " REAL" +
                    ");";

    public LabTestManager(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE);
        seedTests(db);
    }

    private void seedTests(SQLiteDatabase db) {
        insertTest(db, "Complete Blood Count (CBC)", "Measures red/white cells and platelets.", "No special preparation required.", 25.00);
        insertTest(db, "Lipid Profile", "Measures cholesterol and triglycerides.", "Fasting 9-12 hours required.", 35.00);
        insertTest(db, "Thyroid Panel (TSH, T3, T4)", "Evaluates thyroid gland function.", "No special preparation required.", 40.00);
        insertTest(db, "Liver Function Test (LFT)", "Assesses liver health and enzymes.", "Fasting 8-10 hours recommended.", 30.00);
        insertTest(db, "Kidney Function Test (KFT)", "Assesses kidney filtering efficiency.", "Fasting may be required.", 30.00);
        insertTest(db, "HbA1c (Glycated Hemoglobin)", "Measures average blood sugar over 3 months.", "No fasting required.", 28.00);
        insertTest(db, "Vitamin D 25-Hydroxy", "Checks Vitamin D levels.", "No special preparation required.", 45.00);
        insertTest(db, "Urinalysis", "General examination of urine.", "Clean catch urine sample.", 15.00);
    }

    private void insertTest(SQLiteDatabase db, String name, String desc, String prep, double price) {
        ContentValues v = new ContentValues();
        v.put(COLUMN_NAME, name);
        v.put(COLUMN_DESC, desc);
        v.put(COLUMN_PREP, prep);
        v.put(COLUMN_PRICE, price);
        db.insert(TABLE_TESTS, null, v);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TESTS);
        onCreate(db);
    }

    public Cursor getAllTests() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.query(TABLE_TESTS, null, null, null, null, null, null);
    }

    public Cursor getTestById(long id) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.query(TABLE_TESTS, null, COLUMN_ID + "=?", new String[]{String.valueOf(id)}, null, null, null);
    }
}
