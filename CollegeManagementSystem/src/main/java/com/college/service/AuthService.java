package com.college.service;

import com.college.config.DBConnection;
import com.college.dao.UserDAO;
import com.college.exception.AuthenticationException;
import com.college.exception.DatabaseException;
import com.college.model.User;
import com.college.util.PasswordUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Handles login, password verification, and role resolution.
 * No UI interaction – throws typed exceptions for the UI to handle.
 */
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);
    private final UserDAO userDAO = new UserDAO();

    /**
     * Authenticates a user by username + plain-text password.
     *
     * @return the authenticated User object
     * @throws AuthenticationException if credentials are wrong or account is
     *                                 inactive
     * @throws DatabaseException       if DB access fails
     */
    public User login(String username, String plainPassword)
            throws AuthenticationException, DatabaseException {

        if (username == null || username.trim().isEmpty())
            throw new AuthenticationException("Username cannot be empty.");
        if (plainPassword == null || plainPassword.isEmpty())
            throw new AuthenticationException("Password cannot be empty.");

        Connection conn = null;
        try {
            conn = DBConnection.getInstance().getConnection();
            User user = userDAO.findByUsername(conn, username.trim());

            if (user == null) {
                log.warn("Login attempt with unknown username: {}", username);
                throw new AuthenticationException("Invalid username or password.");
            }
            if (!user.isActive()) {
                log.warn("Login attempt on inactive account: {}", username);
                throw new AuthenticationException("Your account has been deactivated. Contact admin.");
            }
            if (!PasswordUtil.verify(plainPassword.trim(), user.getPasswordHash().trim())) {
                log.warn("Wrong password for user: {}", username);
                throw new AuthenticationException("Invalid username or password.");
            }

            log.info("User '{}' logged in with role '{}'.", username, user.getRole());
            return user;

        } catch (SQLException e) {
            throw new DatabaseException("Database error during login.", e);
        } finally {
            DBConnection.closeQuietly(conn);
        }
    }
}
