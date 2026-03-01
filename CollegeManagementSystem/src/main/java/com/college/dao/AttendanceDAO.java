package com.college.dao;

import com.college.exception.DatabaseException;
import com.college.model.Attendance;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO for ATTENDANCE table.
 */
public class AttendanceDAO {

    private static final Logger log = LoggerFactory.getLogger(AttendanceDAO.class);

    private Attendance mapRow(ResultSet rs) throws SQLException {
        Attendance a = new Attendance();
        a.setAttendanceId(rs.getInt("ATTENDANCE_ID"));
        a.setStudentId(rs.getInt("STUDENT_ID"));
        Date d = rs.getDate("ATT_DATE");
        if (d != null)
            a.setAttDate(d.toLocalDate());
        String stat = rs.getString("STATUS");
        a.setStatus(stat != null && !stat.isEmpty() ? stat.charAt(0) : 'A');
        int mb = rs.getInt("MARKED_BY");
        a.setMarkedBy(rs.wasNull() ? null : mb);
        try {
            a.setStudentName(rs.getString("STUDENT_NAME"));
        } catch (SQLException ignored) {
        }
        return a;
    }

    /**
     * Inserts or updates (MERGE) a single attendance record.
     * Oracle MERGE ensures idempotent marking per student per date.
     */
    public void markAttendance(Connection conn, Attendance a) throws DatabaseException {
        String sql = "MERGE INTO ATTENDANCE att " +
                "USING (SELECT ? AS STUDENT_ID, ? AS ATT_DATE FROM DUAL) src " +
                "ON (att.STUDENT_ID = src.STUDENT_ID AND att.ATT_DATE = src.ATT_DATE) " +
                "WHEN MATCHED THEN UPDATE SET att.STATUS = ?, att.MARKED_BY = ? " +
                "WHEN NOT MATCHED THEN INSERT (STUDENT_ID, ATT_DATE, STATUS, MARKED_BY) " +
                "VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, a.getStudentId());
            ps.setDate(2, Date.valueOf(a.getAttDate()));
            ps.setString(3, String.valueOf(a.getStatus()));
            if (a.getMarkedBy() != null)
                ps.setInt(4, a.getMarkedBy());
            else
                ps.setNull(4, Types.INTEGER);
            ps.setInt(5, a.getStudentId());
            ps.setDate(6, Date.valueOf(a.getAttDate()));
            ps.setString(7, String.valueOf(a.getStatus()));
            if (a.getMarkedBy() != null)
                ps.setInt(8, a.getMarkedBy());
            else
                ps.setNull(8, Types.INTEGER);
            ps.executeUpdate();
        } catch (SQLException e) {
            log.error("markAttendance failed: {}", e.getMessage(), e);
            throw new DatabaseException("Failed to mark attendance.", e.getErrorCode(), e);
        }
    }

    public List<Attendance> getByStudentId(Connection conn, int studentId) throws DatabaseException {
        String sql = "SELECT a.*, s.NAME AS STUDENT_NAME FROM ATTENDANCE a " +
                "JOIN STUDENTS s ON a.STUDENT_ID = s.STUDENT_ID " +
                "WHERE a.STUDENT_ID = ? ORDER BY a.ATT_DATE DESC";
        List<Attendance> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next())
                    list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to fetch attendance records.", e.getErrorCode(), e);
        }
        return list;
    }

    public List<Attendance> getByDate(Connection conn, LocalDate date) throws DatabaseException {
        String sql = "SELECT a.*, s.NAME AS STUDENT_NAME FROM ATTENDANCE a " +
                "JOIN STUDENTS s ON a.STUDENT_ID = s.STUDENT_ID " +
                "WHERE a.ATT_DATE = ? ORDER BY s.NAME";
        List<Attendance> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(date));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next())
                    list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to fetch attendance for date.", e.getErrorCode(), e);
        }
        return list;
    }

    /**
     * Calculates attendance percentage for a student.
     * Returns 0.0 if no records exist.
     */
    public double getAttendancePercent(Connection conn, int studentId) throws DatabaseException {
        String sql = "SELECT " +
                "COUNT(*) AS TOTAL, " +
                "SUM(CASE WHEN STATUS = 'P' THEN 1 ELSE 0 END) AS PRESENT " +
                "FROM ATTENDANCE WHERE STUDENT_ID = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    int total = rs.getInt("TOTAL");
                    int present = rs.getInt("PRESENT");
                    if (total == 0)
                        return 0.0;
                    return (present * 100.0) / total;
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to calculate attendance percentage.", e.getErrorCode(), e);
        }
        return 0.0;
    }

    /**
     * Returns list of students with attendance below the given threshold (%).
     */
    public List<int[]> getStudentsBelowAttendance(Connection conn, double threshold)
            throws DatabaseException {
        String sql = "SELECT STUDENT_ID, " +
                "ROUND(SUM(CASE WHEN STATUS='P' THEN 1 ELSE 0 END) * 100.0 / COUNT(*), 2) AS PCT " +
                "FROM ATTENDANCE GROUP BY STUDENT_ID " +
                "HAVING ROUND(SUM(CASE WHEN STATUS='P' THEN 1 ELSE 0 END) * 100.0 / COUNT(*), 2) < ?";
        List<int[]> result = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, threshold);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(new int[] { rs.getInt("STUDENT_ID"), (int) rs.getDouble("PCT") });
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to query low-attendance students.", e.getErrorCode(), e);
        }
        return result;
    }
}
