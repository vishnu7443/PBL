package com.college.model;

/**
 * Represents an academic department.
 */
public class Department {

    private int deptId;
    private String deptName;
    private String deptCode;

    public Department() {
    }

    public Department(int deptId, String deptName, String deptCode) {
        this.deptId = deptId;
        this.deptName = deptName;
        this.deptCode = deptCode;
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

    public String getDeptCode() {
        return deptCode;
    }

    public void setDeptCode(String v) {
        this.deptCode = v;
    }

    /** Used in JComboBox display */
    @Override
    public String toString() {
        return deptName + " (" + deptCode + ")";
    }
}
