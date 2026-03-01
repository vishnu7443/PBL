package com.college.model;

/**
 * Represents an authenticated system user.
 * Roles: ADMIN, STAFF, STUDENT
 */
public class User {

    private int userId;
    private String username;
    private String passwordHash;
    private String role; // ADMIN | STAFF | STUDENT
    private Integer refId; // FK to STUDENTS.STUDENT_ID or STAFF.STAFF_ID
    private boolean active;

    public User() {
    }

    public User(int userId, String username, String passwordHash,
            String role, Integer refId, boolean active) {
        this.userId = userId;
        this.username = username;
        this.passwordHash = passwordHash;
        this.role = role;
        this.refId = refId;
        this.active = active;
    }

    // ── Getters & Setters ──
    public int getUserId() {
        return userId;
    }

    public void setUserId(int v) {
        this.userId = v;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String v) {
        this.username = v;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String v) {
        this.passwordHash = v;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String v) {
        this.role = v;
    }

    public Integer getRefId() {
        return refId;
    }

    public void setRefId(Integer v) {
        this.refId = v;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean v) {
        this.active = v;
    }

    @Override
    public String toString() {
        return "User{userId=" + userId + ", username=" + username + ", role=" + role + "}";
    }
}
