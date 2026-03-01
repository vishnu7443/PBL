package com.college.service;

import com.college.config.DBConnection;
import com.college.dao.StudentDAO;
import com.college.dao.UserDAO;
import com.college.exception.DatabaseException;
import com.college.exception.ValidationException;
import com.college.model.Student;
import com.college.model.User;
import com.college.util.PasswordUtil;
import com.college.util.ValidationUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

/**
 * Business logic for student operations.
 * addStudent() uses a manual transaction to atomically create
 * the STUDENTS record AND the corresponding USERS login account.
 */
public class StudentService {

    private static final Logger log = LoggerFactory.getLogger(StudentService.class);
    private final StudentDAO studentDAO = new StudentDAO();
    private final UserDAO userDAO = new UserDAO();

    public Student addStudent(Student student, String username, String password)
            throws ValidationException, DatabaseException {

        ValidationUtil.requireNonEmpty(student.getName(), "Name");
        ValidationUtil.validateEmail(student.getEmail());
        ValidationUtil.validatePhone(student.getPhone());
        ValidationUtil.validateDOB(student.getDob());
        ValidationUtil.requirePositiveId(student.getDeptId(), "Department");
        ValidationUtil.requireNonEmpty(username, "Username");
        ValidationUtil.requireNonEmpty(password, "Password");

        Connection conn = null;
        try {
            conn = DBConnection.getInstance().getConnection();
            conn.setAutoCommit(false);

            int studentId = studentDAO.insert(conn, student);
            student.setStudentId(studentId);

            User user = new User();
            user.setUsername(username);
            user.setPasswordHash(PasswordUtil.hashPassword(password));
            user.setRole("STUDENT");
            user.setRefId(studentId);
            userDAO.insert(conn, user);

            conn.commit();
            log.info("Student {} (ID={}) added with login '{}'.", student.getName(), studentId, username);
            return student;

        } catch (DatabaseException e) {
            DBConnection.rollbackAndClose(conn);
            conn = null;
            throw e;
        } catch (SQLException e) {
            DBConnection.rollbackAndClose(conn);
            conn = null;
            throw new DatabaseException("Failed to add student. All changes rolled back.", e);
        } finally {
            DBConnection.closeQuietly(conn);
        }
    }

    public void updateStudent(Student student) throws ValidationException, DatabaseException {
        ValidationUtil.requireNonEmpty(student.getName(), "Name");
        ValidationUtil.validateEmail(student.getEmail());
        ValidationUtil.validatePhone(student.getPhone());
        ValidationUtil.validateDOB(student.getDob());
        ValidationUtil.requirePositiveId(student.getDeptId(), "Department");

        Connection conn = null;
        try {
            conn = DBConnection.getInstance().getConnection();
            studentDAO.update(conn, student);
            log.info("Student ID={} updated.", student.getStudentId());
        } catch (SQLException e) {
            throw new DatabaseException("Failed to update student.", e);
        } finally {
            DBConnection.closeQuietly(conn);
        }
    }

    public void deleteStudent(int studentId) throws DatabaseException {
        Connection conn = null;
        try {
            conn = DBConnection.getInstance().getConnection();
            studentDAO.delete(conn, studentId);
            log.info("Student ID={} deleted.", studentId);
        } catch (SQLException e) {
            throw new DatabaseException("Failed to delete student.", e);
        } finally {
            DBConnection.closeQuietly(conn);
        }
    }

    public Student getStudentById(int studentId) throws DatabaseException {
        Connection conn = null;
        try {
            conn = DBConnection.getInstance().getConnection();
            return studentDAO.findById(conn, studentId);
        } catch (SQLException e) {
            throw new DatabaseException("Failed to fetch student.", e);
        } finally {
            DBConnection.closeQuietly(conn);
        }
    }

    public List<Student> getAllStudents() throws DatabaseException {
        Connection conn = null;
        try {
            conn = DBConnection.getInstance().getConnection();
            return studentDAO.findAll(conn);
        } catch (SQLException e) {
            throw new DatabaseException("Failed to load students.", e);
        } finally {
            DBConnection.closeQuietly(conn);
        }
    }

    public List<Student> searchStudents(Map<String, Object> filters) throws DatabaseException {
        Connection conn = null;
        try {
            conn = DBConnection.getInstance().getConnection();
            return studentDAO.searchWithFilters(conn, filters);
        } catch (SQLException e) {
            throw new DatabaseException("Failed to search students.", e);
        } finally {
            DBConnection.closeQuietly(conn);
        }
    }

    public int getTotalStudentCount() throws DatabaseException {
        Connection conn = null;
        try {
            conn = DBConnection.getInstance().getConnection();
            return studentDAO.count(conn);
        } catch (SQLException e) {
            throw new DatabaseException("Failed to count students.", e);
        } finally {
            DBConnection.closeQuietly(conn);
        }
    }
}
