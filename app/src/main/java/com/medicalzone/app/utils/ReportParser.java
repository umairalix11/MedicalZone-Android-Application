package com.medicalzone.app.utils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Turns OCR output from a photographed lab report into structured values.
 * <ol>
 *   <li>{@link #buildRows}: OCR engines often return table columns as separate blocks.
 *       Lines are regrouped into table rows by their vertical position, then read left to right.</li>
 *   <li>{@link #parse}: each row is matched against known lab parameters and their aliases
 *       (e.g. "Hb", "HGB", "Haemoglobin"), then the result, unit and reference range are extracted.</li>
 * </ol>
 * Pure Java (no Android imports) so it can be unit-tested on the JVM.
 */
public final class ReportParser {
    private ReportParser() { }

    /** One recognised text line with its bounding box in image pixels. */
    public static final class OcrLine {
        final String text;
        final int left, top, right, bottom;

        public OcrLine(String text, int left, int top, int right, int bottom) {
            this.text = text;
            this.left = left;
            this.top = top;
            this.right = right;
            this.bottom = bottom;
        }

        float centerY() { return (top + bottom) / 2f; }

        int height() { return Math.max(1, bottom - top); }
    }

    /** One detected lab value. Fields are editable so the user can correct OCR mistakes. */
    public static final class Row {
        public final String name;
        public String value;
        public String unit;
        public String range;

        Row(String name, String value, String unit, String range) {
            this.name = name;
            this.value = value;
            this.unit = unit;
            this.range = range;
        }

        public boolean isOutOfRange() {
            return ReportParser.isOutOfRange(value, range);
        }
    }

    private static final class Param {
        final String name, unit, range, group;
        final List<Pattern> aliases = new ArrayList<>();

        Param(String group, String name, String unit, String range, String... aliases) {
            this.group = group;
            this.name = name;
            this.unit = unit;
            this.range = range;
            for (String a : aliases) {
                this.aliases.add(Pattern.compile("(?<![a-z0-9])" + Pattern.quote(a) + "(?![a-z0-9])"));
            }
        }
    }

    /** Order matters: more specific names come first (HbA1c before Hb, VLDL before LDL). */
    private static final List<Param> PARAMS = new ArrayList<>();

    static {
        add("Diabetes", "HbA1c", "%", "4.0 - 5.6", "hba1c", "hb a1c", "glycated hemoglobin", "glycosylated hemoglobin", "a1c");
        add("Diabetes", "Fasting Glucose", "mg/dL", "70 - 100", "fasting glucose", "fasting blood sugar", "glucose fasting",
                "blood sugar fasting", "fbs", "fasting blood glucose");
        add("Diabetes", "Random Glucose", "mg/dL", "70 - 140", "random blood sugar", "random glucose", "rbs", "blood sugar random");
        add("CBC", "MCHC", "g/dL", "32 - 36", "mchc");
        add("CBC", "MCH", "pg", "27 - 33", "mch");
        add("CBC", "MCV", "fL", "80 - 100", "mcv");
        add("CBC", "Hemoglobin", "g/dL", "13.0 - 17.0", "hemoglobin", "haemoglobin", "hgb", "hb");
        add("CBC", "WBC Count", "x10^9/L", "4.0 - 11.0", "total leucocyte count", "total leukocyte count", "white blood cells",
                "wbc count", "total wbc", "wbc", "tlc", "leucocytes", "leukocytes");
        add("CBC", "RBC Count", "x10^12/L", "4.5 - 5.9", "red blood cells", "rbc count", "rbc");
        add("CBC", "Platelets", "x10^9/L", "150 - 400", "platelet count", "platelets", "plt");
        add("CBC", "Hematocrit", "%", "40 - 52", "hematocrit", "haematocrit", "hct", "pcv");
        add("CBC", "Neutrophils", "%", "40 - 75", "neutrophils", "neutrophil");
        add("CBC", "Lymphocytes", "%", "20 - 45", "lymphocytes", "lymphocyte");
        add("Lipid Profile", "VLDL", "mg/dL", "5 - 40", "vldl");
        add("Lipid Profile", "HDL Cholesterol", "mg/dL", "> 40", "hdl cholesterol", "hdl");
        add("Lipid Profile", "LDL Cholesterol", "mg/dL", "< 130", "ldl cholesterol", "ldl");
        add("Lipid Profile", "Triglycerides", "mg/dL", "< 150", "triglycerides", "triglyceride", "tg");
        add("Lipid Profile", "Total Cholesterol", "mg/dL", "< 200", "total cholesterol", "cholesterol total",
                "serum cholesterol", "cholesterol");
        add("Liver Function Test", "Bilirubin Total", "mg/dL", "0.2 - 1.2", "total bilirubin", "bilirubin total", "bilirubin");
        add("Liver Function Test", "ALT (SGPT)", "U/L", "7 - 56", "sgpt", "alt");
        add("Liver Function Test", "AST (SGOT)", "U/L", "10 - 40", "sgot", "ast");
        add("Liver Function Test", "Alkaline Phosphatase", "U/L", "44 - 147", "alkaline phosphatase", "alk phos", "alp");
        add("Liver Function Test", "Albumin", "g/dL", "3.5 - 5.0", "albumin");
        add("Thyroid Profile", "TSH", "uIU/mL", "0.4 - 4.0", "tsh");
        add("Thyroid Profile", "Free T3", "pg/mL", "2.3 - 4.2", "free t3", "ft3", "t3");
        add("Thyroid Profile", "Free T4", "ng/dL", "0.8 - 1.8", "free t4", "ft4", "t4");
        add("Vitamin D", "25-OH Vitamin D", "ng/mL", "30 - 100", "25 oh vitamin d", "25-oh vitamin d", "vitamin d", "vit d");
        add("Kidney Function Test", "Creatinine", "mg/dL", "0.6 - 1.3", "serum creatinine", "creatinine");
        add("Kidney Function Test", "Uric Acid", "mg/dL", "3.4 - 7.0", "uric acid");
        add("Kidney Function Test", "Urea", "mg/dL", "15 - 45", "blood urea", "urea", "bun");
        add("Kidney Function Test", "Sodium", "mmol/L", "135 - 145", "sodium", "na+");
        add("Kidney Function Test", "Potassium", "mmol/L", "3.5 - 5.1", "potassium", "k+");
    }

    private static void add(String group, String name, String unit, String range, String... aliases) {
        PARAMS.add(new Param(group, name, unit, range, aliases));
    }

    private static final String NUM = "(\\d+(?:\\.\\d+)?)";
    private static final Pattern RANGE = Pattern.compile(NUM + "\\s*(?:-|–|—|to)\\s*" + NUM);
    private static final Pattern LIMIT = Pattern.compile("([<>]=?|≤|≥)\\s*" + NUM);
    private static final Pattern NUMBER = Pattern.compile("(?<![\\d.])" + NUM);
    private static final Pattern QUALITATIVE = Pattern.compile("(?<![a-z])(negative|positive|nil|trace|absent|present)(?![a-z])");
    private static final String[] UNITS = {"x10^9/l", "x10^12/l", "10^3/ul", "10^6/ul", "uiu/ml", "miu/l", "mmol/l",
            "mg/dl", "g/dl", "ng/ml", "ng/dl", "pg/ml", "iu/l", "u/l", "/hpf", "cells/cumm", "/cumm", "fl", "pg", "%"};

    /** Regroups OCR lines into table rows (same baseline), each read left to right. */
    public static List<String> buildRows(List<OcrLine> lines) {
        List<String> rows = new ArrayList<>();
        if (lines == null || lines.isEmpty()) return rows;
        List<OcrLine> sorted = new ArrayList<>(lines);
        Collections.sort(sorted, (a, b) -> Float.compare(a.centerY(), b.centerY()));

        List<Integer> heights = new ArrayList<>();
        for (OcrLine l : sorted) heights.add(l.height());
        Collections.sort(heights);
        float tolerance = heights.get(heights.size() / 2) * 0.6f;

        List<OcrLine> current = new ArrayList<>();
        float rowY = 0;
        for (OcrLine l : sorted) {
            if (current.isEmpty() || Math.abs(l.centerY() - rowY) <= tolerance) {
                current.add(l);
                rowY = 0;
                for (OcrLine c : current) rowY += c.centerY();
                rowY /= current.size();
            } else {
                rows.add(join(current));
                current.clear();
                current.add(l);
                rowY = l.centerY();
            }
        }
        if (!current.isEmpty()) rows.add(join(current));
        return rows;
    }

    private static String join(List<OcrLine> row) {
        List<OcrLine> copy = new ArrayList<>(row);
        Collections.sort(copy, (a, b) -> Integer.compare(a.left, b.left));
        StringBuilder sb = new StringBuilder();
        for (OcrLine l : copy) {
            if (sb.length() > 0) sb.append("   ");
            sb.append(l.text.trim());
        }
        return sb.toString();
    }

    /** Extracts known lab parameters from table rows. Each parameter is reported once. */
    public static List<Row> parse(List<String> rows) {
        Map<String, Row> found = new LinkedHashMap<>();
        for (String raw : rows) {
            String row = raw.toLowerCase(Locale.ROOT).replaceAll("(?<=\\d),(?=\\d)", "");
            for (Param p : PARAMS) {
                if (found.containsKey(p.name)) continue;
                Matcher alias = firstMatch(p, row);
                if (alias == null) continue;
                Row r = extract(p, row, alias.end());
                if (r != null) found.put(p.name, r);
                break; // one parameter per row
            }
        }
        return new ArrayList<>(found.values());
    }

    private static Matcher firstMatch(Param p, String row) {
        for (Pattern a : p.aliases) {
            Matcher m = a.matcher(row);
            if (m.find()) return m;
        }
        return null;
    }

    private static Row extract(Param p, String row, int afterName) {
        String rest = row.substring(afterName);

        String range = null;
        Matcher rm = RANGE.matcher(rest);
        Matcher lm = LIMIT.matcher(rest);
        int rangeStart = -1, rangeEnd = -1;
        if (rm.find()) {
            range = rm.group(1) + " - " + rm.group(2);
            rangeStart = rm.start();
            rangeEnd = rm.end();
        } else if (lm.find()) {
            String op = lm.group(1).startsWith("<") || lm.group(1).equals("≤") ? "<" : ">";
            range = op + " " + lm.group(2);
            rangeStart = lm.start();
            rangeEnd = lm.end();
        }
        String withoutRange = rangeStart >= 0
                ? rest.substring(0, rangeStart) + " " + rest.substring(rangeEnd) : rest;

        String value = null;
        Matcher q = QUALITATIVE.matcher(withoutRange);
        Matcher n = NUMBER.matcher(withoutRange);
        if (n.find()) value = n.group(1);
        else if (q.find()) value = capitalize(q.group(1));
        if (value == null) return null;

        // Unit printed on the report wins. If the report has its own range but the unit was
        // not readable, leave it blank rather than guess a unit that may not match that range.
        String unit = range != null ? "" : p.unit;
        String compact = rest.replace(" ", "");
        for (String u : UNITS) {
            if (compact.contains(u)) {
                unit = prettyUnit(u);
                break;
            }
        }
        return new Row(p.name, value, unit, range != null ? range : p.range);
    }

    /** Picks a title from the most frequent parameter group, e.g. "Lipid Profile". */
    public static String guessTitle(List<Row> rows) {
        Map<String, Integer> counts = new LinkedHashMap<>();
        Set<String> names = new HashSet<>();
        for (Row r : rows) names.add(r.name);
        for (Param p : PARAMS) {
            if (names.contains(p.name)) counts.put(p.group, counts.containsKey(p.group) ? counts.get(p.group) + 1 : 1);
        }
        String best = null;
        int max = 0;
        for (Map.Entry<String, Integer> e : counts.entrySet()) {
            if (e.getValue() > max) {
                best = e.getKey();
                max = e.getValue();
            }
        }
        if (best == null) return "Scanned report";
        return "CBC".equals(best) ? "Complete Blood Count (CBC)" : best;
    }

    /** True when a numeric value falls outside "lo - hi", "< x" or "> x". */
    public static boolean isOutOfRange(String value, String range) {
        try {
            double v = Double.parseDouble(value.trim());
            String r = range.trim();
            if (r.startsWith("<")) return v >= Double.parseDouble(r.substring(1).trim());
            if (r.startsWith(">")) return v <= Double.parseDouble(r.substring(1).trim());
            String[] parts = r.split("-");
            if (parts.length == 2) {
                double lo = Double.parseDouble(parts[0].trim());
                double hi = Double.parseDouble(parts[1].trim());
                return v < lo || v > hi;
            }
        } catch (Exception ignored) {
            // Non-numeric results (e.g. "Negative") are treated as normal.
        }
        return false;
    }

    private static String prettyUnit(String u) {
        switch (u) {
            case "mg/dl": return "mg/dL";
            case "g/dl": return "g/dL";
            case "ng/ml": return "ng/mL";
            case "ng/dl": return "ng/dL";
            case "pg/ml": return "pg/mL";
            case "uiu/ml": return "uIU/mL";
            case "miu/l": return "mIU/L";
            case "mmol/l": return "mmol/L";
            case "iu/l": return "IU/L";
            case "u/l": return "U/L";
            case "x10^9/l": return "x10^9/L";
            case "x10^12/l": return "x10^12/L";
            case "10^3/ul": return "10^3/uL";
            case "10^6/ul": return "10^6/uL";
            case "fl": return "fL";
            case "/hpf": return "/HPF";
            default: return u;
        }
    }

    private static String capitalize(String s) {
        return Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }
}
