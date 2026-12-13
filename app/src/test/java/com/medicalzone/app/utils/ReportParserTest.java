package com.medicalzone.app.utils;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class ReportParserTest {

    @Test
    public void rebuildsTableRowsFromColumns() {
        // OCR usually returns each column as its own block; rows are rebuilt by vertical position.
        List<ReportParser.OcrLine> lines = new ArrayList<>();
        lines.add(new ReportParser.OcrLine("Haemoglobin", 40, 100, 200, 128));
        lines.add(new ReportParser.OcrLine("Platelet Count", 40, 146, 220, 174));
        lines.add(new ReportParser.OcrLine("11.2", 300, 102, 340, 130));
        lines.add(new ReportParser.OcrLine("245", 300, 148, 340, 176));
        lines.add(new ReportParser.OcrLine("13.0 - 17.0", 500, 101, 600, 129));
        lines.add(new ReportParser.OcrLine("150 - 400", 500, 147, 600, 175));
        List<String> rows = ReportParser.buildRows(lines);
        assertEquals(2, rows.size());
        assertTrue(rows.get(0).startsWith("Haemoglobin"));
    }

    @Test
    public void extractsValueUnitAndRange() {
        List<ReportParser.Row> rows = ReportParser.parse(Arrays.asList(
                "Hb A1c   6.4   %   4.0-5.6",
                "Haemoglobin (Hb)   11.2   g/dL   13.0 - 17.0",
                "Cholesterol   245   mg/dl   < 200",
                "Patient: Ali Khan   Age 34"));
        assertEquals(3, rows.size());
        ReportParser.Row hba1c = rows.get(0);
        assertEquals("HbA1c", hba1c.name);
        assertEquals("6.4", hba1c.value);
        assertTrue(hba1c.isOutOfRange());
        assertEquals("Hemoglobin", rows.get(1).name);
        assertEquals("g/dL", rows.get(1).unit);
        assertEquals("< 200", rows.get(2).range);
    }

    @Test
    public void rangeChecks() {
        assertFalse(ReportParser.isOutOfRange("14.1", "13.0 - 17.0"));
        assertTrue(ReportParser.isOutOfRange("38", "> 40"));
        assertFalse(ReportParser.isOutOfRange("Negative", "Negative"));
    }
}
