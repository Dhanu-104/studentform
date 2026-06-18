package com.example.studentattendancemanager.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studentattendancemanager.R;
import com.example.studentattendancemanager.models.Student;

import java.util.List;

/**
 * RecyclerView adapter that displays a list of students with edit/delete actions.
 */
public class StudentAdapter extends RecyclerView.Adapter<StudentAdapter.StudentViewHolder> {

    public interface OnStudentActionListener {
        void onEdit(Student student);
        void onDelete(Student student);
    }

    private final List<Student> students;
    private final OnStudentActionListener listener;

    public StudentAdapter(List<Student> students, OnStudentActionListener listener) {
        this.students = students;
        this.listener = listener;
    }

    @NonNull
    @Override
    public StudentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_student, parent, false);
        return new StudentViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull StudentViewHolder holder, int position) {
        Student student = students.get(position);
        holder.tvName.setText(student.getName());
        holder.tvRoll.setText("Roll: " + student.getRollNumber());
        holder.tvClass.setText("Class: " + student.getClassName());

        holder.btnEdit.setOnClickListener(v -> {
            if (listener != null) listener.onEdit(student);
        });
        holder.btnDelete.setOnClickListener(v -> {
            if (listener != null) listener.onDelete(student);
        });
    }

    @Override
    public int getItemCount() {
        return students.size();
    }

    static class StudentViewHolder extends RecyclerView.ViewHolder {
        final TextView tvName;
        final TextView tvRoll;
        final TextView tvClass;
        final View btnEdit;
        final View btnDelete;

        StudentViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvStudentName);
            tvRoll = itemView.findViewById(R.id.tvStudentRoll);
            tvClass = itemView.findViewById(R.id.tvStudentClass);
            btnEdit = itemView.findViewById(R.id.btnEditStudent);
            btnDelete = itemView.findViewById(R.id.btnDeleteStudent);
        }
    }
}
