package com.college.service;

import com.college.config.DBConnection;
import com.college.dao.FeeDAO;
import com.college.exception.DatabaseException;
import com.college.exception.ValidationException;
import com.college.model.Fee;
import com.college.util.ValidationUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * Business logic for fee management.
 * payFee() updates the paid amount and returns the refreshed fee record for
 * receipt generation.
 */
public class FeeService {

    private static final Logger log = LoggerFactory.getLogger(FeeService.class);
    private final FeeDAO feeDAO = new FeeDAO();

    public Fee createFeeRecord(Fee fee) throws ValidationException, DatabaseException {
        ValidationUtil.requirePositiveId(fee.getStudentId(), "Student");
        ValidationUtil.validateAmount(fee.getTotalAmount());
        ValidationUtil.requireNonEmpty(fee.getAcademicYear(), "Academic Year");

        Connection conn = null;
        try {
            conn = DBConnection.getInstance().getConnection();
            int feeId = feeDAO.insert(conn, fee);
            return feeDAO.findById(conn, feeId);
        } catch (SQLException e) {
            throw new DatabaseException("Failed to create fee record.", e);
        } finally {
            DBConnection.closeQuietly(conn);
        }
    }

    /**
     * Processes a fee payment atomically.
     * Updates PAID_AMOUNT and refreshes the record for receipt generation.
     */
    public Fee payFee(int feeId, double paymentAmount) throws ValidationException, DatabaseException {
        ValidationUtil.validateAmount(paymentAmount);

        Connection conn = null;
        try {
            conn = DBConnection.getInstance().getConnection();
            conn.setAutoCommit(false);

            Fee existing = feeDAO.findById(conn, feeId);
            if (existing == null)
                throw new DatabaseException("Fee record not found.");
            if (paymentAmount > existing.getPendingAmount() + 0.001)
                throw new ValidationException("Amount",
                        "Payment amount (₹" + paymentAmount +
                                ") exceeds pending amount (₹" + existing.getPendingAmount() + ").");

            feeDAO.updatePayment(conn, feeId, paymentAmount);
            Fee updated = feeDAO.findById(conn, feeId);
            conn.commit();

            log.info("Fee payment: feeId={}, amount={}, remaining={}.",
                    feeId, paymentAmount, updated != null ? updated.getPendingAmount() : "?");
            return updated;

        } catch (DatabaseException e) {
            DBConnection.rollbackAndClose(conn);
            conn = null;
            throw e;
        } catch (ValidationException e) {
            DBConnection.rollbackAndClose(conn);
            conn = null;
            throw e;
        } catch (SQLException e) {
            DBConnection.rollbackAndClose(conn);
            conn = null;
            throw new DatabaseException("Fee payment failed. Changes rolled back.", e);
        } finally {
            DBConnection.closeQuietly(conn);
        }
    }

    public List<Fee> getFeesByStudent(int studentId) throws DatabaseException {
        Connection conn = null;
        try {
            conn = DBConnection.getInstance().getConnection();
            return feeDAO.getByStudentId(conn, studentId);
        } catch (SQLException e) {
            throw new DatabaseException("Failed to load fees.", e);
        } finally {
            DBConnection.closeQuietly(conn);
        }
    }

    public List<Fee> getAllPendingFees() throws DatabaseException {
        Connection conn = null;
        try {
            conn = DBConnection.getInstance().getConnection();
            return feeDAO.getPendingFees(conn);
        } catch (SQLException e) {
            throw new DatabaseException("Failed to load pending fees.", e);
        } finally {
            DBConnection.closeQuietly(conn);
        }
    }

    public List<Fee> getAllFees() throws DatabaseException {
        Connection conn = null;
        try {
            conn = DBConnection.getInstance().getConnection();
            return feeDAO.findAll(conn);
        } catch (SQLException e) {
            throw new DatabaseException("Failed to load all fees.", e);
        } finally {
            DBConnection.closeQuietly(conn);
        }
    }
}
