package com.example.studentattendancemanager.models;

/**
 * Model class representing a Student record.
 */
public class Student {

    private int id;
    private String name;
    private String rollNumber;
    private String className;

    public Student() {
    }

    public Student(int id, String name, String rollNumber, String className) {
        this.id = id;
        this.name = name;
        this.rollNumber = rollNumber;
        this.className = className;
    }

    public Student(String name, String rollNumber, String className) {
        this.name = name;
        this.rollNumber = rollNumber;
        this.className = className;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getRollNumber() {
        return rollNumber;
    }

    public void setRollNumber(String rollNumber) {
        this.rollNumber = rollNumber;
    }

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }
}
