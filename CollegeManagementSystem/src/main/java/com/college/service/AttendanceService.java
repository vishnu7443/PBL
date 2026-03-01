package com.college.service;

import com.college.config.DBConnection;
import com.college.dao.AttendanceDAO;
import com.college.exception.DatabaseException;
import com.college.model.Attendance;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 * Business logic for attendance marking and reporting.
 */
public class AttendanceService {

    private static final Logger log = LoggerFactory.getLogger(AttendanceService.class);
    private final AttendanceDAO attendanceDAO = new AttendanceDAO();

    /** Mark attendance for a single student. Uses MERGE (idempotent). */
    public void markAttendance(int studentId, LocalDate date, char status, int markedByUserId)
            throws DatabaseException {
        Attendance a = new Attendance(studentId, date, status, markedByUserId);
        Connection conn = null;
        try {
            conn = DBConnection.getInstance().getConnection();
            attendanceDAO.markAttendance(conn, a);
            log.info("Attendance marked: student={}, date={}, status={}.", studentId, date, status);
        } catch (SQLException e) {
            throw new DatabaseException("Failed to mark attendance.", e);
        } finally {
            DBConnection.closeQuietly(conn);
        }
    }

    /** Mark attendance for multiple students at once in one transaction. */
    public void markBulkAttendance(List<Attendance> records, int markedByUserId)
            throws DatabaseException {
        if (records == null || records.isEmpty())
            return;
        Connection conn = null;
        try {
            conn = DBConnection.getInstance().getConnection();
            conn.setAutoCommit(false);
            for (Attendance a : records) {
                a.setMarkedBy(markedByUserId);
                attendanceDAO.markAttendance(conn, a);
            }
            conn.commit();
            log.info("Bulk attendance marked for {} students.", records.size());
        } catch (DatabaseException e) {
            DBConnection.rollbackAndClose(conn);
            conn = null;
            throw e;
        } catch (SQLException e) {
            DBConnection.rollbackAndClose(conn);
            conn = null;
            throw new DatabaseException("Failed to save bulk attendance. Changes rolled back.", e);
        } finally {
            DBConnection.closeQuietly(conn);
        }
    }

    public List<Attendance> getAttendanceByStudent(int studentId) throws DatabaseException {
        Connection conn = null;
        try {
            conn = DBConnection.getInstance().getConnection();
            return attendanceDAO.getByStudentId(conn, studentId);
        } catch (SQLException e) {
            throw new DatabaseException("Failed to load attendance records.", e);
        } finally {
            DBConnection.closeQuietly(conn);
        }
    }

    public List<Attendance> getAttendanceByDate(LocalDate date) throws DatabaseException {
        Connection conn = null;
        try {
            conn = DBConnection.getInstance().getConnection();
            return attendanceDAO.getByDate(conn, date);
        } catch (SQLException e) {
            throw new DatabaseException("Failed to load attendance by date.", e);
        } finally {
            DBConnection.closeQuietly(conn);
        }
    }

    public double getAttendancePercentage(int studentId) throws DatabaseException {
        Connection conn = null;
        try {
            conn = DBConnection.getInstance().getConnection();
            return attendanceDAO.getAttendancePercent(conn, studentId);
        } catch (SQLException e) {
            throw new DatabaseException("Failed to calculate attendance percentage.", e);
        } finally {
            DBConnection.closeQuietly(conn);
        }
    }
}
