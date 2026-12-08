package com.example.medicalzone;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class ReportDBHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "medicalzone_reports.db";
    private static final int DATABASE_VERSION = 1;

    public static final String TABLE_REPORTS = "reports";
    public static final String COLUMN_ID = "id";
    public static final String COLUMN_USER_ID = "patient_id";
    public static final String COLUMN_TITLE = "report_title";
    public static final String COLUMN_DATE = "date";
    public static final String COLUMN_PDF = "pdf_name";

    private static final String CREATE_TABLE =
            "CREATE TABLE " + TABLE_REPORTS + " (" +
                    COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_USER_ID + " INTEGER, " +
                    COLUMN_TITLE + " TEXT, " +
                    COLUMN_DATE + " TEXT, " +
                    COLUMN_PDF + " TEXT" +
                    ");";

    public ReportDBHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_REPORTS);
        onCreate(db);
    }

    public long addReport(long userId, String title, String date, String pdfName) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_USER_ID, userId);
        values.put(COLUMN_TITLE, title);
        values.put(COLUMN_DATE, date);
        values.put(COLUMN_PDF, pdfName);
        return db.insert(TABLE_REPORTS, null, values);
    }

    public Cursor getReportsForUser(long userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.query(TABLE_REPORTS, null,
                COLUMN_USER_ID + "=?",
                new String[]{String.valueOf(userId)}, null, null, COLUMN_ID + " DESC");
    }
}
