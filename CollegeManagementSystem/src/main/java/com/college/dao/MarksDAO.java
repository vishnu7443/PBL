package com.college.dao;

import com.college.exception.DatabaseException;
import com.college.model.Marks;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO for MARKS table.
 * Note: Oracle trigger TRG_CALC_TOTAL auto-fills TOTAL and GRADE on
 * insert/update.
 */
public class MarksDAO {

    private static final Logger log = LoggerFactory.getLogger(MarksDAO.class);

    private Marks mapRow(ResultSet rs) throws SQLException {
        Marks m = new Marks();
        m.setMarkId(rs.getInt("MARK_ID"));
        m.setStudentId(rs.getInt("STUDENT_ID"));
        m.setSubject(rs.getString("SUBJECT"));
        m.setSemester(rs.getInt("SEMESTER"));
        m.setInternal(rs.getInt("INTERNAL"));
        m.setExternal(rs.getInt("EXTERNAL"));
        m.setTotal(rs.getInt("TOTAL"));
        m.setGrade(rs.getString("GRADE"));
        try {
            m.setStudentName(rs.getString("STUDENT_NAME"));
        } catch (SQLException ignored) {
        }
        return m;
    }

    public int insert(Connection conn, Marks m) throws DatabaseException {
        String sql = "INSERT INTO MARKS (STUDENT_ID, SUBJECT, SEMESTER, INTERNAL, EXTERNAL) " +
                "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, new String[] { "MARK_ID" })) {
            ps.setInt(1, m.getStudentId());
            ps.setString(2, m.getSubject());
            ps.setInt(3, m.getSemester());
            ps.setInt(4, m.getInternal());
            ps.setInt(5, m.getExternal());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next())
                    return keys.getInt(1);
            }
            throw new DatabaseException("Marks inserted but ID not retrieved.");
        } catch (SQLException e) {
            log.error("Marks insert failed: {}", e.getMessage(), e);
            if (e.getErrorCode() == 1)
                throw new DatabaseException("Marks for this student/subject/semester already exist.", e.getErrorCode(),
                        e);
            throw new DatabaseException("Failed to save marks.", e.getErrorCode(), e);
        }
    }

    public void update(Connection conn, Marks m) throws DatabaseException {
        String sql = "UPDATE MARKS SET INTERNAL=?, EXTERNAL=? WHERE MARK_ID=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, m.getInternal());
            ps.setInt(2, m.getExternal());
            ps.setInt(3, m.getMarkId());
            int rows = ps.executeUpdate();
            if (rows == 0)
                throw new DatabaseException("Marks record not found: ID " + m.getMarkId());
        } catch (SQLException e) {
            log.error("Marks update failed: {}", e.getMessage(), e);
            throw new DatabaseException("Failed to update marks.", e.getErrorCode(), e);
        }
    }

    public void delete(Connection conn, int markId) throws DatabaseException {
        String sql = "DELETE FROM MARKS WHERE MARK_ID = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, markId);
            int rows = ps.executeUpdate();
            if (rows == 0)
                throw new DatabaseException("Marks record not found.");
        } catch (SQLException e) {
            throw new DatabaseException("Failed to delete marks.", e.getErrorCode(), e);
        }
    }

    /**
     * Fetches updated marks row AFTER trigger has fired (to read TOTAL & GRADE).
     */
    public Marks findById(Connection conn, int markId) throws DatabaseException {
        String sql = "SELECT m.*, s.NAME AS STUDENT_NAME FROM MARKS m " +
                "JOIN STUDENTS s ON m.STUDENT_ID = s.STUDENT_ID WHERE m.MARK_ID = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, markId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next())
                    return mapRow(rs);
                return null;
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to fetch marks record.", e.getErrorCode(), e);
        }
    }

    public List<Marks> getByStudentId(Connection conn, int studentId) throws DatabaseException {
        String sql = "SELECT m.*, s.NAME AS STUDENT_NAME FROM MARKS m " +
                "JOIN STUDENTS s ON m.STUDENT_ID = s.STUDENT_ID " +
                "WHERE m.STUDENT_ID = ? ORDER BY m.SEMESTER, m.SUBJECT";
        List<Marks> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next())
                    list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to fetch marks for student.", e.getErrorCode(), e);
        }
        return list;
    }

    public List<Marks> getBySubjectAndSemester(Connection conn, String subject, int semester)
            throws DatabaseException {
        String sql = "SELECT m.*, s.NAME AS STUDENT_NAME FROM MARKS m " +
                "JOIN STUDENTS s ON m.STUDENT_ID = s.STUDENT_ID " +
                "WHERE m.SUBJECT = ? AND m.SEMESTER = ? ORDER BY s.NAME";
        List<Marks> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, subject);
            ps.setInt(2, semester);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next())
                    list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to fetch marks by subject.", e.getErrorCode(), e);
        }
        return list;
    }
}
