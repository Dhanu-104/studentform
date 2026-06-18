package com.example.studentattendancemanager.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studentattendancemanager.R;
import com.example.studentattendancemanager.adapters.AttendanceAdapter;
import com.example.studentattendancemanager.database.DatabaseHelper;
import com.example.studentattendancemanager.models.Attendance;
import com.example.studentattendancemanager.models.Student;
import com.example.studentattendancemanager.utils.DateUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Marks attendance for all students for the current date.
 * Duplicate entries for the same date are handled by the database helper
 * (it updates the existing record instead of inserting a new one).
 */
public class AttendanceActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private AttendanceAdapter adapter;
    private final List<Student> students = new ArrayList<>();
    private String currentDate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_attendance);
        setTitle("Mark Attendance");

        dbHelper = new DatabaseHelper(this);
        currentDate = DateUtils.getCurrentDate();

        TextView tvDate = findViewById(R.id.tvAttendanceDate);
        tvDate.setText("Date: " + currentDate);

        TextView tvEmpty = findViewById(R.id.tvEmptyAttendance);
        RecyclerView recyclerView = findViewById(R.id.recyclerAttendance);
        Button btnSave = findViewById(R.id.btnSaveAttendance);

        students.addAll(dbHelper.getAllStudents());
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new AttendanceAdapter(students);
        recyclerView.setAdapter(adapter);

        if (students.isEmpty()) {
            tvEmpty.setVisibility(View.VISIBLE);
            btnSave.setEnabled(false);
        }

        btnSave.setOnClickListener(v -> saveAttendance());
    }

    private void saveAttendance() {
        Map<Integer, String> statusMap = adapter.getStatusMap();
        int saved = 0;
        for (Map.Entry<Integer, String> entry : statusMap.entrySet()) {
            Attendance attendance = new Attendance(entry.getKey(), currentDate, entry.getValue());
            dbHelper.saveAttendance(attendance);
            saved++;
        }
        Toast.makeText(this, "Attendance saved for " + saved + " students",
                Toast.LENGTH_SHORT).show();
        finish();
    }
}
