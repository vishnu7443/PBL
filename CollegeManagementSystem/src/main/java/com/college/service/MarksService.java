package com.college.service;

import com.college.config.DBConnection;
import com.college.dao.MarksDAO;
import com.college.exception.DatabaseException;
import com.college.exception.ValidationException;
import com.college.model.Marks;
import com.college.util.ValidationUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * Business logic for marks management.
 * Oracle trigger TRG_CALC_TOTAL auto-computes TOTAL and GRADE.
 */
public class MarksService {

    private static final Logger log = LoggerFactory.getLogger(MarksService.class);
    private final MarksDAO marksDAO = new MarksDAO();

    /**
     * Validates and inserts marks. After insert, re-reads the row to get
     * trigger-populated TOTAL and GRADE fields.
     */
    public Marks addMarks(Marks marks) throws ValidationException, DatabaseException {
        ValidationUtil.requirePositiveId(marks.getStudentId(), "Student");
        ValidationUtil.requireNonEmpty(marks.getSubject(), "Subject");
        ValidationUtil.validateMarks(marks.getInternal(), "Internal Marks");
        ValidationUtil.validateMarks(marks.getExternal(), "External Marks");

        Connection conn = null;
        try {
            conn = DBConnection.getInstance().getConnection();
            conn.setAutoCommit(false);

            int markId = marksDAO.insert(conn, marks);
            Marks saved = marksDAO.findById(conn, markId);
            conn.commit();

            log.info("Marks saved: student={}, subject={}, total={}, grade={}.",
                    marks.getStudentId(), marks.getSubject(),
                    saved != null ? saved.getTotal() : "?",
                    saved != null ? saved.getGrade() : "?");
            return saved;

        } catch (DatabaseException e) {
            DBConnection.rollbackAndClose(conn);
            conn = null;
            throw e;
        } catch (SQLException e) {
            DBConnection.rollbackAndClose(conn);
            conn = null;
            throw new DatabaseException("Failed to save marks.", e);
        } finally {
            DBConnection.closeQuietly(conn);
        }
    }

    public Marks updateMarks(Marks marks) throws ValidationException, DatabaseException {
        ValidationUtil.validateMarks(marks.getInternal(), "Internal Marks");
        ValidationUtil.validateMarks(marks.getExternal(), "External Marks");

        Connection conn = null;
        try {
            conn = DBConnection.getInstance().getConnection();
            conn.setAutoCommit(false);
            marksDAO.update(conn, marks);
            Marks updated = marksDAO.findById(conn, marks.getMarkId());
            conn.commit();
            return updated;
        } catch (DatabaseException e) {
            DBConnection.rollbackAndClose(conn);
            conn = null;
            throw e;
        } catch (SQLException e) {
            DBConnection.rollbackAndClose(conn);
            conn = null;
            throw new DatabaseException("Failed to update marks.", e);
        } finally {
            DBConnection.closeQuietly(conn);
        }
    }

    public void deleteMarks(int markId) throws DatabaseException {
        Connection conn = null;
        try {
            conn = DBConnection.getInstance().getConnection();
            marksDAO.delete(conn, markId);
        } catch (SQLException e) {
            throw new DatabaseException("Failed to delete marks.", e);
        } finally {
            DBConnection.closeQuietly(conn);
        }
    }

    public List<Marks> getMarksByStudent(int studentId) throws DatabaseException {
        Connection conn = null;
        try {
            conn = DBConnection.getInstance().getConnection();
            return marksDAO.getByStudentId(conn, studentId);
        } catch (SQLException e) {
            throw new DatabaseException("Failed to load marks.", e);
        } finally {
            DBConnection.closeQuietly(conn);
        }
    }

    public List<Marks> getMarksBySubject(String subject, int semester) throws DatabaseException {
        Connection conn = null;
        try {
            conn = DBConnection.getInstance().getConnection();
            return marksDAO.getBySubjectAndSemester(conn, subject, semester);
        } catch (SQLException e) {
            throw new DatabaseException("Failed to load marks by subject.", e);
        } finally {
            DBConnection.closeQuietly(conn);
        }
    }
}
