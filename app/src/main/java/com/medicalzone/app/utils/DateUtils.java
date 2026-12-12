package com.medicalzone.app.utils;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/** Dates are stored as yyyy-MM-dd, times as HH:mm, timestamps as yyyy-MM-dd HH:mm:ss. */
public final class DateUtils {
    private static final Locale L = Locale.ENGLISH;
    public static final String DATE = "yyyy-MM-dd";
    public static final String STAMP = "yyyy-MM-dd HH:mm:ss";

    private DateUtils() { }

    public static String today() { return new SimpleDateFormat(DATE, L).format(new Date()); }

    public static String nowTime() { return new SimpleDateFormat("HH:mm", L).format(new Date()); }

    public static String nowStamp() { return new SimpleDateFormat(STAMP, L).format(new Date()); }

    public static List<String> nextDays(int count) {
        List<String> days = new ArrayList<>();
        Calendar c = Calendar.getInstance();
        SimpleDateFormat f = new SimpleDateFormat(DATE, L);
        for (int i = 0; i < count; i++) {
            days.add(f.format(c.getTime()));
            c.add(Calendar.DAY_OF_MONTH, 1);
        }
        return days;
    }

    private static Date parse(String value, String pattern) {
        try {
            Date d = new SimpleDateFormat(pattern, L).parse(value);
            return d == null ? new Date() : d;
        } catch (ParseException | NullPointerException e) {
            return new Date();
        }
    }

    private static String fmt(String date, String pattern) {
        return new SimpleDateFormat(pattern, L).format(parse(date, DATE));
    }

    /** "Mon, 14 Dec" */
    public static String pretty(String date) { return fmt(date, "EEE, d MMM"); }

    /** "Monday, 14 December 2026" */
    public static String prettyLong(String date) { return fmt(date, "EEEE, d MMMM yyyy"); }

    public static String dayName(String date) {
        if (date.equals(today())) return "Today";
        return fmt(date, "EEE");
    }

    public static String dayNumber(String date) { return fmt(date, "d"); }

    public static String monthShort(String date) { return fmt(date, "MMM").toUpperCase(L); }

    /** "14:30" -> "02:30 PM" */
    public static String time12(String hhmm) {
        return new SimpleDateFormat("hh:mm a", L).format(parse(hhmm, "HH:mm"));
    }

    public static boolean isToday(String date) { return today().equals(date); }

    public static String greeting() {
        int h = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        if (h < 5) return "Good night";
        if (h < 12) return "Good morning";
        if (h < 17) return "Good afternoon";
        return "Good evening";
    }

    public static String stampPretty(String stamp) {
        return new SimpleDateFormat("d MMM yyyy, hh:mm a", L).format(parse(stamp, STAMP));
    }

    /** "Just now", "12m ago", "3h ago", "Yesterday", or a short date. */
    public static String relative(String stamp) {
        long diff = System.currentTimeMillis() - parse(stamp, STAMP).getTime();
        long minutes = Math.max(0, diff / 60000L);
        if (minutes < 1) return "Just now";
        if (minutes < 60) return minutes + "m ago";
        long hours = minutes / 60;
        if (hours < 24) return hours + "h ago";
        if (hours < 48) return "Yesterday";
        return new SimpleDateFormat("d MMM", L).format(parse(stamp, STAMP));
    }
}
