package com.college.dao;

import com.college.exception.DatabaseException;
import com.college.model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;

/**
 * DAO for USERS table. Handles authentication queries only.
 * All mutations (insert user for student/staff) happen in service layer
 * transactions.
 */
public class UserDAO {

    private static final Logger log = LoggerFactory.getLogger(UserDAO.class);

    /**
     * Finds a user by username. Returns null if not found.
     */
    public User findByUsername(Connection conn, String username) throws DatabaseException {
        String sql = "SELECT USER_ID, USERNAME, PASSWORD_HASH, ROLE, REF_ID, IS_ACTIVE " +
                "FROM USERS WHERE USERNAME = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    User u = new User();
                    u.setUserId(rs.getInt("USER_ID"));
                    u.setUsername(rs.getString("USERNAME"));
                    u.setPasswordHash(rs.getString("PASSWORD_HASH"));
                    u.setRole(rs.getString("ROLE"));
                    int refId = rs.getInt("REF_ID");
                    u.setRefId(rs.wasNull() ? null : refId);
                    String active = rs.getString("IS_ACTIVE");
                    u.setActive("Y".equalsIgnoreCase(active) || "1".equals(active));
                    return u;
                }
                return null;
            }
        } catch (SQLException e) {
            log.error("findByUsername failed: {}", e.getMessage(), e);
            throw new DatabaseException("Failed to query user record.", e.getErrorCode(), e);
        }
    }

    /**
     * Inserts a new user record. Uses the provided connection (caller manages
     * transaction).
     */
    public void insert(Connection conn, User user) throws DatabaseException {
        String sql = "INSERT INTO USERS (USERNAME, PASSWORD_HASH, ROLE, REF_ID) " +
                "VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, user.getUsername());
            ps.setString(2, user.getPasswordHash());
            ps.setString(3, user.getRole());
            if (user.getRefId() != null)
                ps.setInt(4, user.getRefId());
            else
                ps.setNull(4, Types.INTEGER);
            ps.executeUpdate();
            log.info("User '{}' inserted with role {}.", user.getUsername(), user.getRole());
        } catch (SQLException e) {
            log.error("User insert failed: {}", e.getMessage(), e);
            if (e.getErrorCode() == 1) // ORA-00001: unique constraint violated
                throw new DatabaseException("Username '" + user.getUsername() + "' already exists.", e.getErrorCode(),
                        e);
            throw new DatabaseException("Failed to create user account.", e.getErrorCode(), e);
        }
    }

    /**
     * Returns user_id for a given username (for ref_id linking after insert).
     */
    public int getGeneratedUserId(Connection conn, String username) throws DatabaseException {
        String sql = "SELECT USER_ID FROM USERS WHERE USERNAME = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next())
                    return rs.getInt("USER_ID");
                throw new DatabaseException("User not found after insert: " + username);
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error fetching generated user ID.", e.getErrorCode(), e);
        }
    }
}
