package com.example.studentattendancemanager.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studentattendancemanager.R;
import com.example.studentattendancemanager.adapters.StudentAdapter;
import com.example.studentattendancemanager.database.DatabaseHelper;
import com.example.studentattendancemanager.models.Student;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;

/**
 * Lists all students in a RecyclerView with search, add, edit and delete.
 */
public class StudentListActivity extends AppCompatActivity
        implements StudentAdapter.OnStudentActionListener {

    private DatabaseHelper dbHelper;
    private StudentAdapter adapter;
    private final List<Student> studentList = new ArrayList<>();
    private TextView tvEmpty;
    private TextInputEditText etSearch;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_list);

        dbHelper = new DatabaseHelper(this);

        RecyclerView recyclerView = findViewById(R.id.recyclerStudents);
        tvEmpty = findViewById(R.id.tvEmptyStudents);
        etSearch = findViewById(R.id.etSearchStudent);
        FloatingActionButton fab = findViewById(R.id.fabAddStudent);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new StudentAdapter(studentList, this);
        recyclerView.setAdapter(adapter);

        fab.setOnClickListener(v ->
                startActivity(new Intent(this, AddStudentActivity.class)));

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) {
                loadStudents(s.toString());
            }
            @Override public void afterTextChanged(Editable s) {}
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        String query = etSearch.getText() != null ? etSearch.getText().toString() : "";
        loadStudents(query);
    }

    private void loadStudents(String query) {
        studentList.clear();
        studentList.addAll(dbHelper.searchStudents(query));
        adapter.notifyDataSetChanged();
        tvEmpty.setVisibility(studentList.isEmpty() ? View.VISIBLE : View.GONE);
    }

    @Override
    public void onEdit(Student student) {
        Intent intent = new Intent(this, AddStudentActivity.class);
        intent.putExtra(AddStudentActivity.EXTRA_STUDENT_ID, student.getId());
        intent.putExtra(AddStudentActivity.EXTRA_NAME, student.getName());
        intent.putExtra(AddStudentActivity.EXTRA_ROLL, student.getRollNumber());
        intent.putExtra(AddStudentActivity.EXTRA_CLASS, student.getClassName());
        startActivity(intent);
    }

    @Override
    public void onDelete(final Student student) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Student")
                .setMessage("Are you sure you want to delete " + student.getName() + "?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    dbHelper.deleteStudent(student.getId());
                    String query = etSearch.getText() != null ? etSearch.getText().toString() : "";
                    loadStudents(query);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
