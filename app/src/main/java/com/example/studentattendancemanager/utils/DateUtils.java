package com.example.studentattendancemanager.utils;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Helper methods for working with dates in a consistent format (yyyy-MM-dd).
 */
public final class DateUtils {

    public static final String DATE_FORMAT = "yyyy-MM-dd";

    private DateUtils() {
    }

    /** Returns today's date as a yyyy-MM-dd string. */
    public static String getCurrentDate() {
        SimpleDateFormat sdf = new SimpleDateFormat(DATE_FORMAT, Locale.getDefault());
        return sdf.format(new Date());
    }

    /** Formats a Date object as a yyyy-MM-dd string. */
    public static String formatDate(Date date) {
        SimpleDateFormat sdf = new SimpleDateFormat(DATE_FORMAT, Locale.getDefault());
        return sdf.format(date);
    }

    /** Formats day/month/year integers as a yyyy-MM-dd string. */
    public static String formatDate(int year, int month, int day) {
        return String.format(Locale.getDefault(), "%04d-%02d-%02d", year, month + 1, day);
    }
}
