package com.medicalzone.app.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;

import com.medicalzone.app.models.LabTest;
import com.medicalzone.app.models.Report;
import com.medicalzone.app.utils.DateUtils;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/** Laboratory test catalogue, bookings and the patient's PDF reports. */
public class LabManager {
    private final DBHelperUtils helper;

    public LabManager(Context context) {
        helper = DBHelperUtils.getInstance(context);
    }

    public List<LabTest> getTests(String query) {
        String q = "%" + (query == null ? "" : query.trim()) + "%";
        List<LabTest> list = new ArrayList<>();
        Cursor c = helper.getReadableDatabase().rawQuery(
                "SELECT * FROM lab_tests WHERE name LIKE ? OR category LIKE ? ORDER BY price ASC",
                new String[]{q, q});
        try {
            while (c.moveToNext()) list.add(map(c));
        } finally {
            DBHelperUtils.close(c);
        }
        return list;
    }

    public LabTest getTest(long id) {
        Cursor c = helper.getReadableDatabase().rawQuery("SELECT * FROM lab_tests WHERE id = ?",
                new String[]{String.valueOf(id)});
        try {
            return c.moveToFirst() ? map(c) : null;
        } finally {
            DBHelperUtils.close(c);
        }
    }

    public LabTest findByName(String name) {
        Cursor c = helper.getReadableDatabase().rawQuery("SELECT * FROM lab_tests WHERE name LIKE ? LIMIT 1",
                new String[]{name + "%"});
        try {
            return c.moveToFirst() ? map(c) : null;
        } finally {
            DBHelperUtils.close(c);
        }
    }

    public long bookTest(long patientId, long testId, String date) {
        ContentValues v = new ContentValues();
        v.put("patient_id", patientId);
        v.put("test_id", testId);
        v.put("date", date);
        v.put("status", "BOOKED");
        v.put("created_at", DateUtils.nowStamp());
        return helper.getWritableDatabase().insert(DBHelperUtils.T_LAB_BOOKINGS, null, v);
    }

    public long addReport(long patientId, String title, String testName, String date, String path) {
        return addReport(patientId, title, testName, date, path, Report.SOURCE_LAB, null);
    }

    public long addReport(long patientId, String title, String testName, String date, String path,
                          String source, String extractedText) {
        ContentValues v = new ContentValues();
        v.put("patient_id", patientId);
        v.put("title", title);
        v.put("test_name", testName);
        v.put("date", date);
        v.put("file_path", path);
        v.put("source", source);
        v.put("extracted_text", extractedText);
        return helper.getWritableDatabase().insert(DBHelperUtils.T_REPORTS, null, v);
    }

    /** Reports whose PDF still exists on disk, newest first. */
    public List<Report> getReports(long patientId) {
        List<Report> list = new ArrayList<>();
        Cursor c = helper.getReadableDatabase().rawQuery(
                "SELECT * FROM reports WHERE patient_id = ? ORDER BY id DESC", new String[]{String.valueOf(patientId)});
        try {
            while (c.moveToNext()) {
                Report r = new Report();
                r.id = DBHelperUtils.lng(c, "id");
                r.patientId = DBHelperUtils.lng(c, "patient_id");
                r.title = DBHelperUtils.str(c, "title");
                r.testName = DBHelperUtils.str(c, "test_name");
                r.date = DBHelperUtils.str(c, "date");
                r.filePath = DBHelperUtils.str(c, "file_path");
                r.source = DBHelperUtils.str(c, "source");
                r.extractedText = DBHelperUtils.str(c, "extracted_text");
                if (new File(r.filePath).exists()) list.add(r);
            }
        } finally {
            DBHelperUtils.close(c);
        }
        return list;
    }

    public int countReports(long patientId) {
        return (int) helper.scalar("SELECT COUNT(*) FROM reports WHERE patient_id = ?", String.valueOf(patientId));
    }

    private static LabTest map(Cursor c) {
        LabTest t = new LabTest();
        t.id = DBHelperUtils.lng(c, "id");
        t.name = DBHelperUtils.str(c, "name");
        t.category = DBHelperUtils.str(c, "category");
        t.price = DBHelperUtils.dbl(c, "price");
        t.duration = DBHelperUtils.str(c, "duration");
        t.fasting = DBHelperUtils.integer(c, "fasting") == 1;
        t.preparation = DBHelperUtils.str(c, "preparation");
        t.description = DBHelperUtils.str(c, "description");
        t.parameters = DBHelperUtils.str(c, "parameters");
        return t;
    }
}
