package com.medicalzone.app.models;

/** Summary tile on the admin dashboard. */
public class StatItem {
    public final String label;
    public final String value;
    public final String hint;
    public final int iconRes;
    public final int tintColor;
    public final int bgColor;

    public StatItem(String label, String value, String hint, int iconRes, int tintColor, int bgColor) {
        this.label = label;
        this.value = value;
        this.hint = hint;
        this.iconRes = iconRes;
        this.tintColor = tintColor;
        this.bgColor = bgColor;
    }
}
