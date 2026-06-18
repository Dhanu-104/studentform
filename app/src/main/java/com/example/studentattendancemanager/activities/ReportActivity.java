package com.example.studentattendancemanager.activities;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.studentattendancemanager.R;
import com.example.studentattendancemanager.database.DatabaseHelper;
import com.example.studentattendancemanager.models.Attendance;
import com.example.studentattendancemanager.models.Student;
import com.example.studentattendancemanager.utils.DateUtils;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

/**
 * Reports screen: view attendance history, filter by date,
 * and view student-wise attendance percentage.
 */
public class ReportActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private LinearLayout container;
    private TextView tvEmpty;
    private String selectedDate = null;
    private final List<Student> students = new ArrayList<>();
    private MaterialAutoCompleteTextView dropdownStudent;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_report);
        setTitle("Reports");

        dbHelper = new DatabaseHelper(this);
        container = findViewById(R.id.reportContainer);
        tvEmpty = findViewById(R.id.tvEmptyReport);
        TextView tvSelectedDate = findViewById(R.id.tvSelectedDate);
        Button btnPickDate = findViewById(R.id.btnPickDate);
        Button btnClearDate = findViewById(R.id.btnClearDate);
        dropdownStudent = findViewById(R.id.dropdownStudent);

        // Populate the student-wise dropdown.
        students.addAll(dbHelper.getAllStudents());
        List<String> names = new ArrayList<>();
        names.add("All students");
        for (Student s : students) {
            names.add(s.getName() + " (" + s.getRollNumber() + ")");
        }
        dropdownStudent.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_1, names));
        dropdownStudent.setText("All students", false);
        dropdownStudent.setOnItemClickListener((parent, view, position, id) -> {
            if (position == 0) {
                loadReport();
            } else {
                showStudentReport(students.get(position - 1));
            }
        });

        btnPickDate.setOnClickListener(v -> {
            Calendar c = Calendar.getInstance();
            DatePickerDialog dialog = new DatePickerDialog(this, (view, year, month, day) -> {
                selectedDate = DateUtils.formatDate(year, month, day);
                tvSelectedDate.setText("Filter: " + selectedDate);
                loadReport();
            }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH));
            dialog.show();
        });

        btnClearDate.setOnClickListener(v -> {
            selectedDate = null;
            tvSelectedDate.setText("Filter: All dates");
            loadReport();
        });

        loadReport();
    }

    /** Loads attendance history (optionally filtered by date). */
    private void loadReport() {
        container.removeAllViews();
        List<Attendance> records = dbHelper.getAttendanceRecords(selectedDate);
        if (records.isEmpty()) {
            tvEmpty.setVisibility(View.VISIBLE);
            return;
        }
        tvEmpty.setVisibility(View.GONE);
        for (Attendance a : records) {
            String line = a.getAttendanceDate() + "  •  " + a.getStudentName() +
                    " (Roll: " + a.getRollNumber() + ")  •  " + a.getStatus();
            container.addView(buildRow(line));
        }
    }

    /** Shows a single student's records plus attendance percentage. */
    private void showStudentReport(Student student) {
        container.removeAllViews();
        double percentage = dbHelper.getAttendancePercentage(student.getId());
        TextView header = buildRow(String.format(Locale.getDefault(),
                "%s — Attendance: %.1f%%", student.getName(), percentage));
        header.setTextSize(16);
        container.addView(header);

        List<Attendance> all = dbHelper.getAttendanceRecords(null);
        boolean any = false;
        for (Attendance a : all) {
            if (a.getStudentId() == student.getId()) {
                any = true;
                container.addView(buildRow(a.getAttendanceDate() + "  •  " + a.getStatus()));
            }
        }
        tvEmpty.setVisibility(any ? View.GONE : View.VISIBLE);
    }

    private TextView buildRow(String text) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextSize(14);
        int pad = (int) (12 * getResources().getDisplayMetrics().density);
        tv.setPadding(pad, pad, pad, pad);
        tv.setBackgroundResource(R.drawable.bg_report_row);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 0, 0, (int) (8 * getResources().getDisplayMetrics().density));
        tv.setLayoutParams(lp);
        return tv;
    }
}
