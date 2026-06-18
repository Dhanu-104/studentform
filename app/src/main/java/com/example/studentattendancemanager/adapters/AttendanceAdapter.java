package com.example.studentattendancemanager.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studentattendancemanager.R;
import com.example.studentattendancemanager.models.Student;
import com.example.studentattendancemanager.utils.Constants;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * RecyclerView adapter used on the Attendance screen.
 * Each row shows a student plus Present/Absent radio buttons.
 * The chosen status per student id is tracked in {@link #statusMap}.
 */
public class AttendanceAdapter extends RecyclerView.Adapter<AttendanceAdapter.AttendanceViewHolder> {

    private final List<Student> students;
    // studentId -> status ("Present"/"Absent")
    private final Map<Integer, String> statusMap = new HashMap<>();

    public AttendanceAdapter(List<Student> students) {
        this.students = students;
        // Default everyone to Present.
        for (Student s : students) {
            statusMap.put(s.getId(), Constants.STATUS_PRESENT);
        }
    }

    public Map<Integer, String> getStatusMap() {
        return statusMap;
    }

    @NonNull
    @Override
    public AttendanceViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_attendance, parent, false);
        return new AttendanceViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AttendanceViewHolder holder, int position) {
        Student student = students.get(position);
        holder.tvName.setText(student.getName());
        holder.tvRoll.setText("Roll: " + student.getRollNumber());

        // Avoid triggering the listener while restoring state.
        holder.radioGroup.setOnCheckedChangeListener(null);
        String status = statusMap.get(student.getId());
        if (Constants.STATUS_ABSENT.equals(status)) {
            holder.rbAbsent.setChecked(true);
        } else {
            holder.rbPresent.setChecked(true);
        }

        holder.radioGroup.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.rbPresent) {
                statusMap.put(student.getId(), Constants.STATUS_PRESENT);
            } else if (checkedId == R.id.rbAbsent) {
                statusMap.put(student.getId(), Constants.STATUS_ABSENT);
            }
        });
    }

    @Override
    public int getItemCount() {
        return students.size();
    }

    static class AttendanceViewHolder extends RecyclerView.ViewHolder {
        final TextView tvName;
        final TextView tvRoll;
        final RadioGroup radioGroup;
        final RadioButton rbPresent;
        final RadioButton rbAbsent;

        AttendanceViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvAttendName);
            tvRoll = itemView.findViewById(R.id.tvAttendRoll);
            radioGroup = itemView.findViewById(R.id.rgStatus);
            rbPresent = itemView.findViewById(R.id.rbPresent);
            rbAbsent = itemView.findViewById(R.id.rbAbsent);
        }
    }
}
