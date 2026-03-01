package com.college.dao;

import com.college.exception.DatabaseException;
import com.college.model.Department;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO for DEPARTMENTS table.
 */
public class DepartmentDAO {

    private static final Logger log = LoggerFactory.getLogger(DepartmentDAO.class);

    public List<Department> findAll(Connection conn) throws DatabaseException {
        String sql = "SELECT DEPT_ID, DEPT_NAME, DEPT_CODE FROM DEPARTMENTS ORDER BY DEPT_NAME";
        List<Department> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Department(
                        rs.getInt("DEPT_ID"),
                        rs.getString("DEPT_NAME"),
                        rs.getString("DEPT_CODE")));
            }
        } catch (SQLException e) {
            log.error("findAll departments failed: {}", e.getMessage(), e);
            throw new DatabaseException("Failed to load departments.", e.getErrorCode(), e);
        }
        return list;
    }

    public void insert(Connection conn, Department dept) throws DatabaseException {
        String sql = "INSERT INTO DEPARTMENTS (DEPT_NAME, DEPT_CODE) VALUES (?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, dept.getDeptName());
            ps.setString(2, dept.getDeptCode());
            ps.executeUpdate();
        } catch (SQLException e) {
            log.error("Department insert failed: {}", e.getMessage(), e);
            if (e.getErrorCode() == 1)
                throw new DatabaseException("Department '" + dept.getDeptName() + "' already exists.", e.getErrorCode(),
                        e);
            throw new DatabaseException("Failed to add department.", e.getErrorCode(), e);
        }
    }

    public void delete(Connection conn, int deptId) throws DatabaseException {
        String sql = "DELETE FROM DEPARTMENTS WHERE DEPT_ID = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, deptId);
            int rows = ps.executeUpdate();
            if (rows == 0)
                throw new DatabaseException("Department not found.");
        } catch (SQLException e) {
            log.error("Department delete failed: {}", e.getMessage(), e);
            if (e.getErrorCode() == 2292) // ORA-02292: integrity constraint
                throw new DatabaseException("Cannot delete department: students or staff are assigned to it.",
                        e.getErrorCode(), e);
            throw new DatabaseException("Failed to delete department.", e.getErrorCode(), e);
        }
    }
}
