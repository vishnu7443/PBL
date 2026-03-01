package com.college.model;

import java.time.LocalDate;

/**
 * Represents a student enrolled in the college.
 */
public class Student {

    private int studentId;
    private String name;
    private String email;
    private String phone;
    private LocalDate dob;
    private int deptId;
    private String deptName; // joined from DEPARTMENTS (read-only display)
    private String address;
    private LocalDate enrollmentDate;
    private String gender;

    public Student() {
    }

    public Student(int studentId, String name, String email, String phone,
            LocalDate dob, int deptId, String address, String gender) {
        this.studentId = studentId;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.dob = dob;
        this.deptId = deptId;
        this.address = address;
        this.gender = gender;
    }

    // ── Getters & Setters ──
    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int v) {
        this.studentId = v;
    }

    public String getName() {
        return name;
    }

    public void setName(String v) {
        this.name = v;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String v) {
        this.email = v;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String v) {
        this.phone = v;
    }

    public LocalDate getDob() {
        return dob;
    }

    public void setDob(LocalDate v) {
        this.dob = v;
    }

    public int getDeptId() {
        return deptId;
    }

    public void setDeptId(int v) {
        this.deptId = v;
    }

    public String getDeptName() {
        return deptName;
    }

    public void setDeptName(String v) {
        this.deptName = v;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String v) {
        this.address = v;
    }

    public LocalDate getEnrollmentDate() {
        return enrollmentDate;
    }

    public void setEnrollmentDate(LocalDate v) {
        this.enrollmentDate = v;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String v) {
        this.gender = v;
    }

    @Override
    public String toString() {
        return "Student{id=" + studentId + ", name=" + name + ", dept=" + deptId + "}";
    }
}
