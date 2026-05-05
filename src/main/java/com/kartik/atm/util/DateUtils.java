package com.kartik.atm.util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

/**
 * Utility for common date/time formatting and calculation tasks.
 */
public class DateUtils {

    public static final DateTimeFormatter DISPLAY_DATE =
            DateTimeFormatter.ofPattern("dd MMM yyyy");

    public static final DateTimeFormatter DISPLAY_DATE_TIME =
            DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");

    public static final DateTimeFormatter SHORT_DATE =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public static final DateTimeFormatter ISO_DATE =
            DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private DateUtils() {}

    /** e.g. {@code 01 Apr 2026} */
    public static String formatDate(LocalDate date) {
        return date == null ? "" : date.format(DISPLAY_DATE);
    }

    /** e.g. {@code 01 Apr 2026, 03:45 PM} */
    public static String formatDateTime(LocalDateTime dt) {
        return dt == null ? "" : dt.format(DISPLAY_DATE_TIME);
    }

    /** e.g. {@code 01/04/2026} */
    public static String formatShort(LocalDate date) {
        return date == null ? "" : date.format(SHORT_DATE);
    }

    /**
     * Returns a human-readable "time ago" string:
     * {@code just now}, {@code 5 minutes ago}, {@code 2 hours ago}, etc.
     */
    public static String timeAgo(LocalDateTime dt) {
        if (dt == null) return "";
        long minutes = ChronoUnit.MINUTES.between(dt, LocalDateTime.now());
        if (minutes < 1)   return "just now";
        if (minutes < 60)  return minutes + " minute" + (minutes == 1 ? "" : "s") + " ago";
        long hours = minutes / 60;
        if (hours < 24)    return hours + " hour" + (hours == 1 ? "" : "s") + " ago";
        long days = hours / 24;
        if (days < 7)      return days + " day" + (days == 1 ? "" : "s") + " ago";
        long weeks = days / 7;
        if (weeks < 4)     return weeks + " week" + (weeks == 1 ? "" : "s") + " ago";
        long months = ChronoUnit.MONTHS.between(dt.toLocalDate(), LocalDate.now());
        if (months < 12)   return months + " month" + (months == 1 ? "" : "s") + " ago";
        long years = months / 12;
        return years + " year" + (years == 1 ? "" : "s") + " ago";
    }

    /** Number of days remaining until the given date (0 if already past). */
    public static long daysUntil(LocalDate target) {
        if (target == null) return 0;
        long days = ChronoUnit.DAYS.between(LocalDate.now(), target);
        return Math.max(0, days);
    }

    /** True if the given {@link LocalDateTime} falls within today. */
    public static boolean isToday(LocalDateTime dt) {
        return dt != null && dt.toLocalDate().equals(LocalDate.now());
    }
}
