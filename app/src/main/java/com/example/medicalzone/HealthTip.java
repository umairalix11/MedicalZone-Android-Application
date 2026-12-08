package com.example.medicalzone;

public class HealthTip {
    private String title;
    private String content;
    private String category;

    public HealthTip(String title, String content, String category) {
        this.title = title;
        this.content = content;
        this.category = category;
    }

    public String getTitle() { return title; }
    public String getContent() { return content; }
    public String getCategory() { return category; }
}
