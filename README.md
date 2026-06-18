# Student Attendance Manager (Android • Java • SQLite)

A simple, Material Design Android app for teachers to manage students and track attendance.

## Tech Stack
- **Language:** Java
- **Database:** SQLite (via `SQLiteOpenHelper`)
- **UI:** XML layouts + Material Components (Material3)
- **Min SDK:** 21 · **Target/Compile SDK:** 34

## Demo Login
- **Username:** `admin`
- **Password:** `admin123`

(Defined in `utils/Constants.java` — change there if needed.)

## Features
1. **Authentication** – Login screen with validation, session via SharedPreferences, logout.
2. **Dashboard** – Welcome message, total students, total attendance records, CardView navigation.
3. **Student Management** – Add / Edit / Delete, RecyclerView list, search by name or roll number.
4. **Attendance** – Per-student Present/Absent, saved with the current date, duplicate-safe (upsert per student/date).
5. **Reports** – History list, filter by date, student-wise records + attendance percentage.
6. **SQLite** – `students` and `attendance` tables with foreign key + cascade delete; full CRUD.

## Project Structure
```
com.example.studentattendancemanager
├── activities  (Login, Dashboard, StudentList, AddStudent, Attendance, Report)
├── adapters    (StudentAdapter, AttendanceAdapter)
├── database    (DatabaseHelper, DatabaseContract)
├── models      (Student, Attendance)
└── utils       (Constants, DateUtils)
```

## How to Run in Android Studio
1. Open Android Studio → **File ▸ Open** → select this `StudentAttendanceManager` folder.
2. Let Gradle sync (it downloads the Gradle/AGP versions automatically).
3. If prompted, accept SDK/Build-Tools installation.
4. Select an emulator or device, then press **Run ▶**.
5. Log in with the demo credentials above.

## Database Schema
**students**: `id` (PK, autoincrement), `name`, `roll_number`, `class_name`
**attendance**: `attendance_id` (PK, autoincrement), `student_id` (FK → students.id, ON DELETE CASCADE), `attendance_date`, `status`

## Notes
- Attendance percentage = (Present records / total records) × 100 per student.
- Saving attendance twice for the same date updates the existing record instead of duplicating it.
- Theme/colors live in `res/values/colors.xml` and `themes.xml`.
