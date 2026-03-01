package com.college.dao;

import com.college.exception.DatabaseException;
import com.college.model.Student;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * DAO for STUDENTS table.
 * Supports full CRUD and dynamic filter-based search using PreparedStatements.
 */
public class StudentDAO {

    private static final Logger log = LoggerFactory.getLogger(StudentDAO.class);

    // ── Mapper ──────────────────────────────────────────────────
    private Student mapRow(ResultSet rs) throws SQLException {
        Student s = new Student();
        s.setStudentId(rs.getInt("STUDENT_ID"));
        s.setName(rs.getString("NAME"));
        s.setEmail(rs.getString("EMAIL"));
        s.setPhone(rs.getString("PHONE"));
        Date dob = rs.getDate("DOB");
        if (dob != null)
            s.setDob(dob.toLocalDate());
        s.setDeptId(rs.getInt("DEPT_ID"));
        s.setAddress(rs.getString("ADDRESS"));
        s.setGender(rs.getString("GENDER"));
        Date enroll = rs.getDate("ENROLLMENT_DATE");
        if (enroll != null)
            s.setEnrollmentDate(enroll.toLocalDate());
        // dept_name may be present if joined
        try {
            s.setDeptName(rs.getString("DEPT_NAME"));
        } catch (SQLException ignored) {
        }
        return s;
    }

    // ── INSERT ───────────────────────────────────────────────────
    public int insert(Connection conn, Student s) throws DatabaseException {
        String sql = "INSERT INTO STUDENTS " +
                "(NAME, EMAIL, PHONE, DOB, DEPT_ID, ADDRESS, GENDER) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, new String[] { "STUDENT_ID" })) {
            ps.setString(1, s.getName());
            ps.setString(2, s.getEmail());
            ps.setString(3, s.getPhone());
            ps.setDate(4, Date.valueOf(s.getDob()));
            ps.setInt(5, s.getDeptId());
            ps.setString(6, s.getAddress());
            ps.setString(7, s.getGender());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next())
                    return keys.getInt(1);
            }
            throw new DatabaseException("Student inserted but ID could not be retrieved.");
        } catch (SQLException e) {
            log.error("Student insert failed: {}", e.getMessage(), e);
            if (e.getErrorCode() == 1)
                throw new DatabaseException("A student with this email already exists.", e.getErrorCode(), e);
            throw new DatabaseException("Failed to add student record.", e.getErrorCode(), e);
        }
    }

    // ── UPDATE ───────────────────────────────────────────────────
    public void update(Connection conn, Student s) throws DatabaseException {
        String sql = "UPDATE STUDENTS SET NAME=?, EMAIL=?, PHONE=?, DOB=?, DEPT_ID=?, " +
                "ADDRESS=?, GENDER=? WHERE STUDENT_ID=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, s.getName());
            ps.setString(2, s.getEmail());
            ps.setString(3, s.getPhone());
            ps.setDate(4, Date.valueOf(s.getDob()));
            ps.setInt(5, s.getDeptId());
            ps.setString(6, s.getAddress());
            ps.setString(7, s.getGender());
            ps.setInt(8, s.getStudentId());
            int rows = ps.executeUpdate();
            if (rows == 0)
                throw new DatabaseException("Student not found: ID " + s.getStudentId());
        } catch (SQLException e) {
            log.error("Student update failed: {}", e.getMessage(), e);
            if (e.getErrorCode() == 1)
                throw new DatabaseException("Another student already uses this email.", e.getErrorCode(), e);
            throw new DatabaseException("Failed to update student record.", e.getErrorCode(), e);
        }
    }

    // ── DELETE ───────────────────────────────────────────────────
    public void delete(Connection conn, int studentId) throws DatabaseException {
        String sql = "DELETE FROM STUDENTS WHERE STUDENT_ID = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            int rows = ps.executeUpdate();
            if (rows == 0)
                throw new DatabaseException("Student not found: ID " + studentId);
        } catch (SQLException e) {
            log.error("Student delete failed: {}", e.getMessage(), e);
            throw new DatabaseException("Failed to delete student record.", e.getErrorCode(), e);
        }
    }

    // ── FIND BY ID ───────────────────────────────────────────────
    public Student findById(Connection conn, int studentId) throws DatabaseException {
        String sql = "SELECT s.*, d.DEPT_NAME FROM STUDENTS s " +
                "JOIN DEPARTMENTS d ON s.DEPT_ID = d.DEPT_ID WHERE s.STUDENT_ID = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next())
                    return mapRow(rs);
                return null;
            }
        } catch (SQLException e) {
            log.error("findById student failed: {}", e.getMessage(), e);
            throw new DatabaseException("Failed to fetch student details.", e.getErrorCode(), e);
        }
    }

    // ── FIND ALL ─────────────────────────────────────────────────
    public List<Student> findAll(Connection conn) throws DatabaseException {
        return searchWithFilters(conn, null);
    }

    /**
     * Dynamic search: accepts optional filters.
     * Supported keys: "name" (LIKE), "email" (LIKE), "phone" (exact),
     * "deptId" (exact), "attendanceBelow" (attendance % < value).
     */
    public List<Student> searchWithFilters(Connection conn, Map<String, Object> filters)
            throws DatabaseException {

        StringBuilder sql = new StringBuilder(
                "SELECT s.*, d.DEPT_NAME FROM STUDENTS s " +
                        "JOIN DEPARTMENTS d ON s.DEPT_ID = d.DEPT_ID WHERE 1=1 ");
        List<Object> params = new ArrayList<>();

        if (filters != null) {
            if (filters.containsKey("name") && filters.get("name") != null) {
                sql.append("AND UPPER(s.NAME) LIKE UPPER(?) ");
                params.add("%" + filters.get("name") + "%");
            }
            if (filters.containsKey("email") && filters.get("email") != null) {
                sql.append("AND UPPER(s.EMAIL) LIKE UPPER(?) ");
                params.add("%" + filters.get("email") + "%");
            }
            if (filters.containsKey("phone") && filters.get("phone") != null) {
                sql.append("AND s.PHONE = ? ");
                params.add(filters.get("phone"));
            }
            if (filters.containsKey("deptId") && filters.get("deptId") != null) {
                sql.append("AND s.DEPT_ID = ? ");
                params.add(filters.get("deptId"));
            }
        }
        sql.append("ORDER BY s.NAME");

        List<Student> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next())
                    list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            log.error("Student search failed: {}", e.getMessage(), e);
            throw new DatabaseException("Failed to search students.", e.getErrorCode(), e);
        }
        return list;
    }

    /**
     * Returns count of students (for dashboard stats).
     */
    public int count(Connection conn) throws DatabaseException {
        try (PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM STUDENTS");
                ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to count students.", e.getErrorCode(), e);
        }
    }
}
