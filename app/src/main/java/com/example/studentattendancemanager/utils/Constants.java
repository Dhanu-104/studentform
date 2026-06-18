package com.example.studentattendancemanager.utils;

/**
 * App-wide constant values.
 */
public final class Constants {

    private Constants() {
    }

    // Demo credentials for the Admin/Teacher login.
    public static final String DEFAULT_USERNAME = "admin";
    public static final String DEFAULT_PASSWORD = "admin123";

    // Attendance status values.
    public static final String STATUS_PRESENT = "Present";
    public static final String STATUS_ABSENT = "Absent";

    // SharedPreferences keys used to remember login session.
    public static final String PREFS_NAME = "sam_prefs";
    public static final String PREF_IS_LOGGED_IN = "is_logged_in";
    public static final String PREF_USERNAME = "username";
}
