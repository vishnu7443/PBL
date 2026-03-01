package com.college.model;

import java.time.LocalDate;

/**
 * Represents a single day's attendance record for a student.
 * Status: P = Present, A = Absent, L = Leave
 */
public class Attendance {

    private int attendanceId;
    private int studentId;
    private String studentName; // display only
    private LocalDate attDate;
    private char status; // 'P' | 'A' | 'L'
    private Integer markedBy; // USER_ID of staff who marked

    public Attendance() {
    }

    public Attendance(int studentId, LocalDate attDate, char status, Integer markedBy) {
        this.studentId = studentId;
        this.attDate = attDate;
        this.status = status;
        this.markedBy = markedBy;
    }

    public int getAttendanceId() {
        return attendanceId;
    }

    public void setAttendanceId(int v) {
        this.attendanceId = v;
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

    public LocalDate getAttDate() {
        return attDate;
    }

    public void setAttDate(LocalDate v) {
        this.attDate = v;
    }

    public char getStatus() {
        return status;
    }

    public void setStatus(char v) {
        this.status = v;
    }

    public Integer getMarkedBy() {
        return markedBy;
    }

    public void setMarkedBy(Integer v) {
        this.markedBy = v;
    }

    public String getStatusFull() {
        switch (status) {
            case 'P':
                return "Present";
            case 'A':
                return "Absent";
            case 'L':
                return "Leave";
            default:
                return "Unknown";
        }
    }
}
