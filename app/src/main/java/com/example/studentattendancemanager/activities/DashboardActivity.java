package com.example.studentattendancemanager.activities;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.studentattendancemanager.R;
import com.example.studentattendancemanager.database.DatabaseHelper;
import com.example.studentattendancemanager.utils.Constants;
import com.google.android.material.card.MaterialCardView;

/**
 * Dashboard showing summary stats and navigation cards.
 */
public class DashboardActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private TextView tvTotalStudents;
    private TextView tvTotalAttendance;
    private TextView tvWelcome;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        dbHelper = new DatabaseHelper(this);

        tvWelcome = findViewById(R.id.tvWelcome);
        tvTotalStudents = findViewById(R.id.tvTotalStudents);
        tvTotalAttendance = findViewById(R.id.tvTotalAttendance);

        SharedPreferences prefs = getSharedPreferences(Constants.PREFS_NAME, MODE_PRIVATE);
        String username = prefs.getString(Constants.PREF_USERNAME, "Teacher");
        tvWelcome.setText("Welcome, " + username + "!");

        MaterialCardView cardStudents = findViewById(R.id.cardManageStudents);
        MaterialCardView cardAttendance = findViewById(R.id.cardMarkAttendance);
        MaterialCardView cardReports = findViewById(R.id.cardViewReports);
        MaterialCardView cardLogout = findViewById(R.id.cardLogout);

        cardStudents.setOnClickListener(v ->
                startActivity(new Intent(this, StudentListActivity.class)));
        cardAttendance.setOnClickListener(v ->
                startActivity(new Intent(this, AttendanceActivity.class)));
        cardReports.setOnClickListener(v ->
                startActivity(new Intent(this, ReportActivity.class)));
        cardLogout.setOnClickListener(v -> logout());
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh stats whenever returning to the dashboard.
        tvTotalStudents.setText(String.valueOf(dbHelper.getStudentCount()));
        tvTotalAttendance.setText(String.valueOf(dbHelper.getAttendanceCount()));
    }

    private void logout() {
        SharedPreferences prefs = getSharedPreferences(Constants.PREFS_NAME, MODE_PRIVATE);
        prefs.edit().clear().apply();
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
