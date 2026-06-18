package com.example.studentattendancemanager.activities;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.studentattendancemanager.R;
import com.example.studentattendancemanager.database.DatabaseHelper;
import com.example.studentattendancemanager.models.Student;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

/**
 * Add or edit a student. When an existing student id is passed via intent
 * extras, the screen operates in edit mode.
 */
public class AddStudentActivity extends AppCompatActivity {

    public static final String EXTRA_STUDENT_ID = "extra_student_id";
    public static final String EXTRA_NAME = "extra_name";
    public static final String EXTRA_ROLL = "extra_roll";
    public static final String EXTRA_CLASS = "extra_class";

    private DatabaseHelper dbHelper;
    private TextInputEditText etName, etRoll, etClass;
    private TextInputLayout tilName, tilRoll, tilClass;
    private int studentId = -1; // -1 means "add" mode

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_student);

        dbHelper = new DatabaseHelper(this);

        etName = findViewById(R.id.etName);
        etRoll = findViewById(R.id.etRoll);
        etClass = findViewById(R.id.etClass);
        tilName = findViewById(R.id.tilName);
        tilRoll = findViewById(R.id.tilRoll);
        tilClass = findViewById(R.id.tilClass);
        Button btnSave = findViewById(R.id.btnSaveStudent);
        TextInputEditText title;

        // Edit mode: pre-fill fields.
        if (getIntent().hasExtra(EXTRA_STUDENT_ID)) {
            studentId = getIntent().getIntExtra(EXTRA_STUDENT_ID, -1);
            etName.setText(getIntent().getStringExtra(EXTRA_NAME));
            etRoll.setText(getIntent().getStringExtra(EXTRA_ROLL));
            etClass.setText(getIntent().getStringExtra(EXTRA_CLASS));
            setTitle("Edit Student");
            btnSave.setText("Update Student");
        } else {
            setTitle("Add Student");
        }

        btnSave.setOnClickListener(v -> saveStudent());
    }

    private void saveStudent() {
        tilName.setError(null);
        tilRoll.setError(null);
        tilClass.setError(null);

        String name = text(etName);
        String roll = text(etRoll);
        String className = text(etClass);

        boolean valid = true;
        if (TextUtils.isEmpty(name)) { tilName.setError("Name is required"); valid = false; }
        if (TextUtils.isEmpty(roll)) { tilRoll.setError("Roll number is required"); valid = false; }
        if (TextUtils.isEmpty(className)) { tilClass.setError("Class name is required"); valid = false; }
        if (!valid) return;

        if (studentId == -1) {
            Student student = new Student(name, roll, className);
            long result = dbHelper.insertStudent(student);
            if (result != -1) {
                Toast.makeText(this, "Student added successfully", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Failed to add student", Toast.LENGTH_SHORT).show();
            }
        } else {
            Student student = new Student(studentId, name, roll, className);
            int rows = dbHelper.updateStudent(student);
            if (rows > 0) {
                Toast.makeText(this, "Student updated successfully", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Failed to update student", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private String text(TextInputEditText et) {
        return et.getText() != null ? et.getText().toString().trim() : "";
    }
}
