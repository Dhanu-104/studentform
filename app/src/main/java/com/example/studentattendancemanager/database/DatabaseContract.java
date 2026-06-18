package com.example.studentattendancemanager.database;

import android.provider.BaseColumns;

/**
 * Central definition of table and column names for the SQLite database.
 */
public final class DatabaseContract {

    private DatabaseContract() {
    }

    /* Students table */
    public static final class StudentEntry implements BaseColumns {
        public static final String TABLE_NAME = "students";
        public static final String COLUMN_ID = "id";
        public static final String COLUMN_NAME = "name";
        public static final String COLUMN_ROLL_NUMBER = "roll_number";
        public static final String COLUMN_CLASS_NAME = "class_name";
    }

    /* Attendance table */
    public static final class AttendanceEntry implements BaseColumns {
        public static final String TABLE_NAME = "attendance";
        public static final String COLUMN_ATTENDANCE_ID = "attendance_id";
        public static final String COLUMN_STUDENT_ID = "student_id";
        public static final String COLUMN_DATE = "attendance_date";
        public static final String COLUMN_STATUS = "status";
    }
}
