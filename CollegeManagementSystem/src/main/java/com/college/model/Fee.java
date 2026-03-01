package com.college.model;

import java.time.LocalDate;

/**
 * Represents a fee record for a student.
 * pendingAmount is a virtual column in Oracle (computed as total - paid).
 */
public class Fee {

    private int feeId;
    private int studentId;
    private String studentName; // display only
    private Integer fsId;
    private double totalAmount;
    private double paidAmount;
    private double pendingAmount; // virtual / computed
    private LocalDate paymentDate;
    private String receiptNo;
    private String academicYear;

    public Fee() {
    }

    public Fee(int studentId, Integer fsId, double totalAmount,
            double paidAmount, String academicYear) {
        this.studentId = studentId;
        this.fsId = fsId;
        this.totalAmount = totalAmount;
        this.paidAmount = paidAmount;
        this.pendingAmount = totalAmount - paidAmount;
        this.academicYear = academicYear;
    }

    public int getFeeId() {
        return feeId;
    }

    public void setFeeId(int v) {
        this.feeId = v;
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

    public Integer getFsId() {
        return fsId;
    }

    public void setFsId(Integer v) {
        this.fsId = v;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(double v) {
        this.totalAmount = v;
    }

    public double getPaidAmount() {
        return paidAmount;
    }

    public void setPaidAmount(double v) {
        this.paidAmount = v;
    }

    public double getPendingAmount() {
        return pendingAmount;
    }

    public void setPendingAmount(double v) {
        this.pendingAmount = v;
    }

    public LocalDate getPaymentDate() {
        return paymentDate;
    }

    public void setPaymentDate(LocalDate v) {
        this.paymentDate = v;
    }

    public String getReceiptNo() {
        return receiptNo;
    }

    public void setReceiptNo(String v) {
        this.receiptNo = v;
    }

    public String getAcademicYear() {
        return academicYear;
    }

    public void setAcademicYear(String v) {
        this.academicYear = v;
    }
}
