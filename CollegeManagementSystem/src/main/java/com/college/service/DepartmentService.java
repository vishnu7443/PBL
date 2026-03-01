package com.college.service;

import com.college.config.DBConnection;
import com.college.dao.DepartmentDAO;
import com.college.exception.DatabaseException;
import com.college.model.Department;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * Business logic for department management.
 */
public class DepartmentService {

    private static final Logger log = LoggerFactory.getLogger(DepartmentService.class);
    private final DepartmentDAO departmentDAO = new DepartmentDAO();

    public List<Department> getAllDepartments() throws DatabaseException {
        Connection conn = null;
        try {
            conn = DBConnection.getInstance().getConnection();
            return departmentDAO.findAll(conn);
        } catch (SQLException e) {
            throw new DatabaseException("Failed to load departments.", e);
        } finally {
            DBConnection.closeQuietly(conn);
        }
    }

    public void addDepartment(Department dept) throws DatabaseException {
        Connection conn = null;
        try {
            conn = DBConnection.getInstance().getConnection();
            departmentDAO.insert(conn, dept);
            log.info("Department added: {}", dept.getDeptName());
        } catch (SQLException e) {
            throw new DatabaseException("Failed to add department.", e);
        } finally {
            DBConnection.closeQuietly(conn);
        }
    }

    public void deleteDepartment(int deptId) throws DatabaseException {
        Connection conn = null;
        try {
            conn = DBConnection.getInstance().getConnection();
            departmentDAO.delete(conn, deptId);
        } catch (SQLException e) {
            throw new DatabaseException("Failed to delete department.", e);
        } finally {
            DBConnection.closeQuietly(conn);
        }
    }
}
