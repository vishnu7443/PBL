package com.college.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Singleton database connection manager.
 * Reads credentials from db.properties on the classpath.
 */
public class DBConnection {

    private static final Logger log = LoggerFactory.getLogger(DBConnection.class);

    private static DBConnection instance;
    private static final Properties props = new Properties();

    static {
        try (InputStream is = DBConnection.class.getClassLoader()
                .getResourceAsStream("db.properties")) {
            if (is == null)
                throw new RuntimeException("db.properties not found on classpath");
            props.load(is);
            Class.forName("oracle.jdbc.OracleDriver");
            log.info("Oracle JDBC driver loaded successfully.");
        } catch (IOException | ClassNotFoundException e) {
            log.error("Failed to initialize DBConnection: {}", e.getMessage(), e);
            throw new ExceptionInInitializerError(e);
        }
    }

    private DBConnection() {
    }

    /**
     * Returns the singleton instance.
     */
    public static DBConnection getInstance() {
        if (instance == null) {
            synchronized (DBConnection.class) {
                if (instance == null) {
                    instance = new DBConnection();
                }
            }
        }
        return instance;
    }

    /**
     * Opens and returns a new JDBC connection.
     * Caller is responsible for closing the connection.
     */
    public Connection getConnection() throws SQLException {
        String url = props.getProperty("db.url");
        String user = props.getProperty("db.username");
        String pass = props.getProperty("db.password");
        Connection conn = DriverManager.getConnection(url, user, pass);
        log.debug("New DB connection opened.");
        return conn;
    }

    /**
     * Safely closes a connection (suppresses null and exception).
     */
    public static void closeQuietly(Connection conn) {
        if (conn != null) {
            try {
                conn.close();
            } catch (SQLException e) {
                log.warn("Error closing connection: {}", e.getMessage());
            }
        }
    }

    /**
     * Safely rolls back and closes a connection on error.
     */
    public static void rollbackAndClose(Connection conn) {
        if (conn != null) {
            try {
                conn.rollback();
                log.warn("Transaction rolled back.");
            } catch (SQLException e) {
                log.error("Rollback failed: {}", e.getMessage());
            } finally {
                closeQuietly(conn);
            }
        }
    }
}
