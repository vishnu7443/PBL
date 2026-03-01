package com.college.service;

import com.college.config.DBConnection;
import com.college.dao.StaffDAO;
import com.college.dao.UserDAO;
import com.college.exception.DatabaseException;
import com.college.exception.ValidationException;
import com.college.model.Staff;
import com.college.model.User;
import com.college.util.PasswordUtil;
import com.college.util.ValidationUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * Business logic for staff management.
 * addStaff() atomically creates STAFF + USERS records.
 */
public class StaffService {

    private static final Logger log = LoggerFactory.getLogger(StaffService.class);
    private final StaffDAO staffDAO = new StaffDAO();
    private final UserDAO userDAO = new UserDAO();

    public Staff addStaff(Staff staff, String username, String password)
            throws ValidationException, DatabaseException {

        ValidationUtil.requireNonEmpty(staff.getName(), "Name");
        ValidationUtil.validateEmail(staff.getEmail());
        ValidationUtil.validatePhone(staff.getPhone());
        ValidationUtil.requirePositiveId(staff.getDeptId(), "Department");
        ValidationUtil.requireNonEmpty(username, "Username");
        ValidationUtil.requireNonEmpty(password, "Password");

        Connection conn = null;
        try {
            conn = DBConnection.getInstance().getConnection();
            conn.setAutoCommit(false);

            int staffId = staffDAO.insert(conn, staff);
            staff.setStaffId(staffId);

            User user = new User();
            user.setUsername(username);
            user.setPasswordHash(PasswordUtil.hashPassword(password));
            user.setRole("STAFF");
            user.setRefId(staffId);
            userDAO.insert(conn, user);

            conn.commit();
            log.info("Staff {} (ID={}) added with login '{}'.", staff.getName(), staffId, username);
            return staff;

        } catch (DatabaseException e) {
            DBConnection.rollbackAndClose(conn);
            conn = null;
            throw e;
        } catch (SQLException e) {
            DBConnection.rollbackAndClose(conn);
            conn = null;
            throw new DatabaseException("Failed to add staff. All changes rolled back.", e);
        } finally {
            DBConnection.closeQuietly(conn);
        }
    }

    public void updateStaff(Staff staff) throws ValidationException, DatabaseException {
        ValidationUtil.requireNonEmpty(staff.getName(), "Name");
        ValidationUtil.validateEmail(staff.getEmail());
        ValidationUtil.validatePhone(staff.getPhone());
        ValidationUtil.requirePositiveId(staff.getDeptId(), "Department");

        Connection conn = null;
        try {
            conn = DBConnection.getInstance().getConnection();
            staffDAO.update(conn, staff);
        } catch (SQLException e) {
            throw new DatabaseException("Failed to update staff.", e);
        } finally {
            DBConnection.closeQuietly(conn);
        }
    }

    public void deleteStaff(int staffId) throws DatabaseException {
        Connection conn = null;
        try {
            conn = DBConnection.getInstance().getConnection();
            staffDAO.delete(conn, staffId);
        } catch (SQLException e) {
            throw new DatabaseException("Failed to delete staff.", e);
        } finally {
            DBConnection.closeQuietly(conn);
        }
    }

    public List<Staff> getAllStaff() throws DatabaseException {
        Connection conn = null;
        try {
            conn = DBConnection.getInstance().getConnection();
            return staffDAO.findAll(conn);
        } catch (SQLException e) {
            throw new DatabaseException("Failed to load staff.", e);
        } finally {
            DBConnection.closeQuietly(conn);
        }
    }

    public Staff getStaffById(int staffId) throws DatabaseException {
        Connection conn = null;
        try {
            conn = DBConnection.getInstance().getConnection();
            return staffDAO.findById(conn, staffId);
        } catch (SQLException e) {
            throw new DatabaseException("Failed to fetch staff.", e);
        } finally {
            DBConnection.closeQuietly(conn);
        }
    }

    public int getTotalStaffCount() throws DatabaseException {
        Connection conn = null;
        try {
            conn = DBConnection.getInstance().getConnection();
            return staffDAO.count(conn);
        } catch (SQLException e) {
            throw new DatabaseException("Failed to count staff.", e);
        } finally {
            DBConnection.closeQuietly(conn);
        }
    }
}
