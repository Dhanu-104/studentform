package com.example.studentattendancemanager.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.studentattendancemanager.database.DatabaseContract.AttendanceEntry;
import com.example.studentattendancemanager.database.DatabaseContract.StudentEntry;
import com.example.studentattendancemanager.models.Attendance;
import com.example.studentattendancemanager.models.Student;

import java.util.ArrayList;
import java.util.List;

/**
 * SQLite database helper handling table creation and all CRUD operations
 * for Students and Attendance.
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    public static final String DATABASE_NAME = "student_attendance.db";
    public static final int DATABASE_VERSION = 1;

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createStudents = "CREATE TABLE " + StudentEntry.TABLE_NAME + " (" +
                StudentEntry.COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                StudentEntry.COLUMN_NAME + " TEXT NOT NULL, " +
                StudentEntry.COLUMN_ROLL_NUMBER + " TEXT NOT NULL, " +
                StudentEntry.COLUMN_CLASS_NAME + " TEXT NOT NULL);";

        String createAttendance = "CREATE TABLE " + AttendanceEntry.TABLE_NAME + " (" +
                AttendanceEntry.COLUMN_ATTENDANCE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                AttendanceEntry.COLUMN_STUDENT_ID + " INTEGER NOT NULL, " +
                AttendanceEntry.COLUMN_DATE + " TEXT NOT NULL, " +
                AttendanceEntry.COLUMN_STATUS + " TEXT NOT NULL, " +
                "FOREIGN KEY(" + AttendanceEntry.COLUMN_STUDENT_ID + ") REFERENCES " +
                StudentEntry.TABLE_NAME + "(" + StudentEntry.COLUMN_ID + ") ON DELETE CASCADE);";

        db.execSQL(createStudents);
        db.execSQL(createAttendance);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + AttendanceEntry.TABLE_NAME);
        db.execSQL("DROP TABLE IF EXISTS " + StudentEntry.TABLE_NAME);
        onCreate(db);
    }

    /* ===================== STUDENT CRUD ===================== */

    /** Inserts a new student. Returns the new row id or -1 on failure. */
    public long insertStudent(Student student) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(StudentEntry.COLUMN_NAME, student.getName());
        values.put(StudentEntry.COLUMN_ROLL_NUMBER, student.getRollNumber());
        values.put(StudentEntry.COLUMN_CLASS_NAME, student.getClassName());
        long id = db.insert(StudentEntry.TABLE_NAME, null, values);
        db.close();
        return id;
    }

    /** Updates an existing student. Returns number of rows affected. */
    public int updateStudent(Student student) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(StudentEntry.COLUMN_NAME, student.getName());
        values.put(StudentEntry.COLUMN_ROLL_NUMBER, student.getRollNumber());
        values.put(StudentEntry.COLUMN_CLASS_NAME, student.getClassName());
        int rows = db.update(StudentEntry.TABLE_NAME, values,
                StudentEntry.COLUMN_ID + " = ?",
                new String[]{String.valueOf(student.getId())});
        db.close();
        return rows;
    }

    /** Deletes a student by id. Returns number of rows affected. */
    public int deleteStudent(int studentId) {
        SQLiteDatabase db = getWritableDatabase();
        int rows = db.delete(StudentEntry.TABLE_NAME,
                StudentEntry.COLUMN_ID + " = ?",
                new String[]{String.valueOf(studentId)});
        db.close();
        return rows;
    }

    /** Fetches all students ordered by name. */
    public List<Student> getAllStudents() {
        return searchStudents(null);
    }

    /**
     * Searches students by name or roll number. Pass null/empty to return all.
     */
    public List<Student> searchStudents(String query) {
        List<Student> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor;
        if (query == null || query.trim().isEmpty()) {
            cursor = db.query(StudentEntry.TABLE_NAME, null, null, null, null, null,
                    StudentEntry.COLUMN_NAME + " ASC");
        } else {
            String like = "%" + query.trim() + "%";
            cursor = db.query(StudentEntry.TABLE_NAME, null,
                    StudentEntry.COLUMN_NAME + " LIKE ? OR " +
                            StudentEntry.COLUMN_ROLL_NUMBER + " LIKE ?",
                    new String[]{like, like}, null, null,
                    StudentEntry.COLUMN_NAME + " ASC");
        }
        while (cursor.moveToNext()) {
            list.add(cursorToStudent(cursor));
        }
        cursor.close();
        db.close();
        return list;
    }

    /** Returns the total number of students. */
    public int getStudentCount() {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + StudentEntry.TABLE_NAME, null);
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        db.close();
        return count;
    }

    private Student cursorToStudent(Cursor cursor) {
        Student s = new Student();
        s.setId(cursor.getInt(cursor.getColumnIndexOrThrow(StudentEntry.COLUMN_ID)));
        s.setName(cursor.getString(cursor.getColumnIndexOrThrow(StudentEntry.COLUMN_NAME)));
        s.setRollNumber(cursor.getString(cursor.getColumnIndexOrThrow(StudentEntry.COLUMN_ROLL_NUMBER)));
        s.setClassName(cursor.getString(cursor.getColumnIndexOrThrow(StudentEntry.COLUMN_CLASS_NAME)));
        return s;
    }

    /* ===================== ATTENDANCE CRUD ===================== */

    /**
     * Returns true if attendance already exists for a student on a given date.
     * Used to prevent duplicate entries for the same date.
     */
    public boolean attendanceExists(int studentId, String date) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(AttendanceEntry.TABLE_NAME, null,
                AttendanceEntry.COLUMN_STUDENT_ID + " = ? AND " +
                        AttendanceEntry.COLUMN_DATE + " = ?",
                new String[]{String.valueOf(studentId), date}, null, null, null);
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        db.close();
        return exists;
    }

    /**
     * Inserts or updates attendance for a student on a date (upsert behaviour),
     * guaranteeing no duplicate entry for the same student/date.
     */
    public long saveAttendance(Attendance attendance) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(AttendanceEntry.COLUMN_STATUS, attendance.getStatus());

        long result;
        if (attendanceExists(attendance.getStudentId(), attendance.getAttendanceDate())) {
            result = db.update(AttendanceEntry.TABLE_NAME, values,
                    AttendanceEntry.COLUMN_STUDENT_ID + " = ? AND " +
                            AttendanceEntry.COLUMN_DATE + " = ?",
                    new String[]{String.valueOf(attendance.getStudentId()),
                            attendance.getAttendanceDate()});
        } else {
            values.put(AttendanceEntry.COLUMN_STUDENT_ID, attendance.getStudentId());
            values.put(AttendanceEntry.COLUMN_DATE, attendance.getAttendanceDate());
            result = db.insert(AttendanceEntry.TABLE_NAME, null, values);
        }
        db.close();
        return result;
    }

    /** Returns the total number of attendance records. */
    public int getAttendanceCount() {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + AttendanceEntry.TABLE_NAME, null);
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        db.close();
        return count;
    }

    /**
     * Fetches attendance records joined with student details.
     * Optionally filter by date (pass null for all).
     */
    public List<Attendance> getAttendanceRecords(String dateFilter) {
        List<Attendance> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();

        String sql = "SELECT a." + AttendanceEntry.COLUMN_ATTENDANCE_ID + ", a." +
                AttendanceEntry.COLUMN_STUDENT_ID + ", a." + AttendanceEntry.COLUMN_DATE + ", a." +
                AttendanceEntry.COLUMN_STATUS + ", s." + StudentEntry.COLUMN_NAME + ", s." +
                StudentEntry.COLUMN_ROLL_NUMBER +
                " FROM " + AttendanceEntry.TABLE_NAME + " a INNER JOIN " +
                StudentEntry.TABLE_NAME + " s ON a." + AttendanceEntry.COLUMN_STUDENT_ID +
                " = s." + StudentEntry.COLUMN_ID;

        String[] args = null;
        if (dateFilter != null && !dateFilter.trim().isEmpty()) {
            sql += " WHERE a." + AttendanceEntry.COLUMN_DATE + " = ?";
            args = new String[]{dateFilter};
        }
        sql += " ORDER BY a." + AttendanceEntry.COLUMN_DATE + " DESC, s." +
                StudentEntry.COLUMN_NAME + " ASC";

        Cursor cursor = db.rawQuery(sql, args);
        while (cursor.moveToNext()) {
            Attendance a = new Attendance();
            a.setAttendanceId(cursor.getInt(0));
            a.setStudentId(cursor.getInt(1));
            a.setAttendanceDate(cursor.getString(2));
            a.setStatus(cursor.getString(3));
            a.setStudentName(cursor.getString(4));
            a.setRollNumber(cursor.getString(5));
            list.add(a);
        }
        cursor.close();
        db.close();
        return list;
    }

    /**
     * Calculates the attendance percentage for a single student.
     * Returns 0 when there are no records.
     */
    public double getAttendancePercentage(int studentId) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor total = db.rawQuery("SELECT COUNT(*) FROM " + AttendanceEntry.TABLE_NAME +
                " WHERE " + AttendanceEntry.COLUMN_STUDENT_ID + " = ?",
                new String[]{String.valueOf(studentId)});
        int totalCount = total.moveToFirst() ? total.getInt(0) : 0;
        total.close();

        Cursor present = db.rawQuery("SELECT COUNT(*) FROM " + AttendanceEntry.TABLE_NAME +
                " WHERE " + AttendanceEntry.COLUMN_STUDENT_ID + " = ? AND " +
                AttendanceEntry.COLUMN_STATUS + " = ?",
                new String[]{String.valueOf(studentId), "Present"});
        int presentCount = present.moveToFirst() ? present.getInt(0) : 0;
        present.close();
        db.close();

        if (totalCount == 0) {
            return 0;
        }
        return (presentCount * 100.0) / totalCount;
    }
}
