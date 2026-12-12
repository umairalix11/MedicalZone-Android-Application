package com.medicalzone.app.models;

/** Curated wellness article. */
public class HealthTip {
    public final String category;
    public final String title;
    public final String summary;
    public final String content;
    public final int readMinutes;
    public final int iconRes;
    public final int tintColor;
    public final int bgColor;

    public HealthTip(String category, String title, String summary, String content,
                     int readMinutes, int iconRes, int tintColor, int bgColor) {
        this.category = category;
        this.title = title;
        this.summary = summary;
        this.content = content;
        this.readMinutes = readMinutes;
        this.iconRes = iconRes;
        this.tintColor = tintColor;
        this.bgColor = bgColor;
    }
}
