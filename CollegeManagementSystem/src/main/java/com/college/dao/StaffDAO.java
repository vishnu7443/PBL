package com.college.dao;

import com.college.exception.DatabaseException;
import com.college.model.Staff;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO for STAFF table.
 */
public class StaffDAO {

    private static final Logger log = LoggerFactory.getLogger(StaffDAO.class);

    private Staff mapRow(ResultSet rs) throws SQLException {
        Staff st = new Staff();
        st.setStaffId(rs.getInt("STAFF_ID"));
        st.setName(rs.getString("NAME"));
        st.setEmail(rs.getString("EMAIL"));
        st.setPhone(rs.getString("PHONE"));
        st.setDeptId(rs.getInt("DEPT_ID"));
        st.setSubject(rs.getString("SUBJECT"));
        st.setDesignation(rs.getString("DESIGNATION"));
        Date jd = rs.getDate("JOIN_DATE");
        if (jd != null)
            st.setJoinDate(jd.toLocalDate());
        try {
            st.setDeptName(rs.getString("DEPT_NAME"));
        } catch (SQLException ignored) {
        }
        return st;
    }

    public int insert(Connection conn, Staff st) throws DatabaseException {
        String sql = "INSERT INTO STAFF (NAME, EMAIL, PHONE, DEPT_ID, SUBJECT, DESIGNATION) " +
                "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, new String[] { "STAFF_ID" })) {
            ps.setString(1, st.getName());
            ps.setString(2, st.getEmail());
            ps.setString(3, st.getPhone());
            ps.setInt(4, st.getDeptId());
            ps.setString(5, st.getSubject());
            ps.setString(6, st.getDesignation());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next())
                    return keys.getInt(1);
            }
            throw new DatabaseException("Staff inserted but ID not retrieved.");
        } catch (SQLException e) {
            log.error("Staff insert failed: {}", e.getMessage(), e);
            if (e.getErrorCode() == 1)
                throw new DatabaseException("A staff member with this email already exists.", e.getErrorCode(), e);
            throw new DatabaseException("Failed to add staff record.", e.getErrorCode(), e);
        }
    }

    public void update(Connection conn, Staff st) throws DatabaseException {
        String sql = "UPDATE STAFF SET NAME=?, EMAIL=?, PHONE=?, DEPT_ID=?, SUBJECT=?, DESIGNATION=? " +
                "WHERE STAFF_ID=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, st.getName());
            ps.setString(2, st.getEmail());
            ps.setString(3, st.getPhone());
            ps.setInt(4, st.getDeptId());
            ps.setString(5, st.getSubject());
            ps.setString(6, st.getDesignation());
            ps.setInt(7, st.getStaffId());
            int rows = ps.executeUpdate();
            if (rows == 0)
                throw new DatabaseException("Staff record not found: ID " + st.getStaffId());
        } catch (SQLException e) {
            log.error("Staff update failed: {}", e.getMessage(), e);
            throw new DatabaseException("Failed to update staff record.", e.getErrorCode(), e);
        }
    }

    public void delete(Connection conn, int staffId) throws DatabaseException {
        String sql = "DELETE FROM STAFF WHERE STAFF_ID = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, staffId);
            int rows = ps.executeUpdate();
            if (rows == 0)
                throw new DatabaseException("Staff record not found: ID " + staffId);
        } catch (SQLException e) {
            log.error("Staff delete failed: {}", e.getMessage(), e);
            throw new DatabaseException("Failed to delete staff record.", e.getErrorCode(), e);
        }
    }

    public Staff findById(Connection conn, int staffId) throws DatabaseException {
        String sql = "SELECT s.*, d.DEPT_NAME FROM STAFF s " +
                "JOIN DEPARTMENTS d ON s.DEPT_ID = d.DEPT_ID WHERE s.STAFF_ID = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, staffId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next())
                    return mapRow(rs);
                return null;
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to fetch staff details.", e.getErrorCode(), e);
        }
    }

    public List<Staff> findAll(Connection conn) throws DatabaseException {
        String sql = "SELECT s.*, d.DEPT_NAME FROM STAFF s " +
                "JOIN DEPARTMENTS d ON s.DEPT_ID = d.DEPT_ID ORDER BY s.NAME";
        List<Staff> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next())
                list.add(mapRow(rs));
        } catch (SQLException e) {
            log.error("Staff findAll failed: {}", e.getMessage(), e);
            throw new DatabaseException("Failed to load staff list.", e.getErrorCode(), e);
        }
        return list;
    }

    public List<Staff> findByDept(Connection conn, int deptId) throws DatabaseException {
        String sql = "SELECT s.*, d.DEPT_NAME FROM STAFF s " +
                "JOIN DEPARTMENTS d ON s.DEPT_ID = d.DEPT_ID WHERE s.DEPT_ID = ? ORDER BY s.NAME";
        List<Staff> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, deptId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next())
                    list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to load staff for department.", e.getErrorCode(), e);
        }
        return list;
    }

    public int count(Connection conn) throws DatabaseException {
        try (PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM STAFF");
                ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to count staff.", e.getErrorCode(), e);
        }
    }
}
