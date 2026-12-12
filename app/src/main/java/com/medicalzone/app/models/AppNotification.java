package com.medicalzone.app.models;

/** In-app alert (table: notifications). */
public class AppNotification {
    public long id;
    public String title;
    public String message;
    public String createdAt;
    public boolean read;
}
