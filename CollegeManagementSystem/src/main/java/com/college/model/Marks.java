package com.college.model;

/**
 * Represents marks for one subject in one semester.
 * TOTAL and GRADE are computed by Oracle trigger TRG_CALC_TOTAL.
 */
public class Marks {

    private int markId;
    private int studentId;
    private String studentName; // display only
    private String subject;
    private int semester;
    private int internal;
    private int external;
    private int total; // set by trigger
    private String grade; // set by trigger

    public Marks() {
    }

    public Marks(int studentId, String subject, int semester, int internal, int external) {
        this.studentId = studentId;
        this.subject = subject;
        this.semester = semester;
        this.internal = internal;
        this.external = external;
    }

    public int getMarkId() {
        return markId;
    }

    public void setMarkId(int v) {
        this.markId = v;
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int v) {
        this.studentId = v;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String v) {
        this.studentName = v;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String v) {
        this.subject = v;
    }

    public int getSemester() {
        return semester;
    }

    public void setSemester(int v) {
        this.semester = v;
    }

    public int getInternal() {
        return internal;
    }

    public void setInternal(int v) {
        this.internal = v;
    }

    public int getExternal() {
        return external;
    }

    public void setExternal(int v) {
        this.external = v;
    }

    public int getTotal() {
        return total;
    }

    public void setTotal(int v) {
        this.total = v;
    }

    public String getGrade() {
        return grade;
    }

    public void setGrade(String v) {
        this.grade = v;
    }
}
