package com.college.model;

import java.time.LocalDate;

/**
 * Represents a staff (faculty) member.
 */
public class Staff {

    private int staffId;
    private String name;
    private String email;
    private String phone;
    private int deptId;
    private String deptName; // display only
    private String subject;
    private String designation;
    private LocalDate joinDate;

    public Staff() {
    }

    public Staff(int staffId, String name, String email, String phone,
            int deptId, String subject, String designation) {
        this.staffId = staffId;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.deptId = deptId;
        this.subject = subject;
        this.designation = designation;
    }

    // ── Getters & Setters ──
    public int getStaffId() {
        return staffId;
    }

    public void setStaffId(int v) {
        this.staffId = v;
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

    public String getSubject() {
        return subject;
    }

    public void setSubject(String v) {
        this.subject = v;
    }

    public String getDesignation() {
        return designation;
    }

    public void setDesignation(String v) {
        this.designation = v;
    }

    public LocalDate getJoinDate() {
        return joinDate;
    }

    public void setJoinDate(LocalDate v) {
        this.joinDate = v;
    }

    @Override
    public String toString() {
        return "Staff{id=" + staffId + ", name=" + name + ", dept=" + deptId + "}";
    }
}
