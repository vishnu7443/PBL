package com.college.dao;

import com.college.exception.DatabaseException;
import com.college.model.Fee;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO for FEES table.
 */
public class FeeDAO {

    private static final Logger log = LoggerFactory.getLogger(FeeDAO.class);

    private Fee mapRow(ResultSet rs) throws SQLException {
        Fee f = new Fee();
        f.setFeeId(rs.getInt("FEE_ID"));
        f.setStudentId(rs.getInt("STUDENT_ID"));
        int fsId = rs.getInt("FS_ID");
        f.setFsId(rs.wasNull() ? null : fsId);
        f.setTotalAmount(rs.getDouble("TOTAL_AMOUNT"));
        f.setPaidAmount(rs.getDouble("PAID_AMOUNT"));
        f.setPendingAmount(rs.getDouble("PENDING_AMOUNT"));
        Date pd = rs.getDate("PAYMENT_DATE");
        if (pd != null)
            f.setPaymentDate(pd.toLocalDate());
        f.setReceiptNo(rs.getString("RECEIPT_NO"));
        f.setAcademicYear(rs.getString("ACADEMIC_YEAR"));
        try {
            f.setStudentName(rs.getString("STUDENT_NAME"));
        } catch (SQLException ignored) {
        }
        return f;
    }

    public int insert(Connection conn, Fee fee) throws DatabaseException {
        String sql = "INSERT INTO FEES (STUDENT_ID, FS_ID, TOTAL_AMOUNT, PAID_AMOUNT, ACADEMIC_YEAR) " +
                "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, new String[] { "FEE_ID" })) {
            ps.setInt(1, fee.getStudentId());
            if (fee.getFsId() != null)
                ps.setInt(2, fee.getFsId());
            else
                ps.setNull(2, Types.INTEGER);
            ps.setDouble(3, fee.getTotalAmount());
            ps.setDouble(4, fee.getPaidAmount());
            ps.setString(5, fee.getAcademicYear());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next())
                    return keys.getInt(1);
            }
            throw new DatabaseException("Fee inserted but ID not retrieved.");
        } catch (SQLException e) {
            log.error("Fee insert failed: {}", e.getMessage(), e);
            throw new DatabaseException("Failed to create fee record.", e.getErrorCode(), e);
        }
    }

    public void updatePayment(Connection conn, int feeId, double amount) throws DatabaseException {
        String sql = "UPDATE FEES SET PAID_AMOUNT = PAID_AMOUNT + ?, PAYMENT_DATE = SYSDATE " +
                "WHERE FEE_ID = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, amount);
            ps.setInt(2, feeId);
            int rows = ps.executeUpdate();
            if (rows == 0)
                throw new DatabaseException("Fee record not found: ID " + feeId);
        } catch (SQLException e) {
            log.error("Fee payment update failed: {}", e.getMessage(), e);
            throw new DatabaseException("Failed to update fee payment.", e.getErrorCode(), e);
        }
    }

    public Fee findById(Connection conn, int feeId) throws DatabaseException {
        String sql = "SELECT f.*, s.NAME AS STUDENT_NAME FROM FEES f " +
                "JOIN STUDENTS s ON f.STUDENT_ID = s.STUDENT_ID WHERE f.FEE_ID = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, feeId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next())
                    return mapRow(rs);
                return null;
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to fetch fee record.", e.getErrorCode(), e);
        }
    }

    public List<Fee> getByStudentId(Connection conn, int studentId) throws DatabaseException {
        String sql = "SELECT f.*, s.NAME AS STUDENT_NAME FROM FEES f " +
                "JOIN STUDENTS s ON f.STUDENT_ID = s.STUDENT_ID " +
                "WHERE f.STUDENT_ID = ? ORDER BY f.ACADEMIC_YEAR DESC";
        List<Fee> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next())
                    list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to fetch fees for student.", e.getErrorCode(), e);
        }
        return list;
    }

    public List<Fee> getPendingFees(Connection conn) throws DatabaseException {
        String sql = "SELECT f.*, s.NAME AS STUDENT_NAME FROM FEES f " +
                "JOIN STUDENTS s ON f.STUDENT_ID = s.STUDENT_ID " +
                "WHERE f.PENDING_AMOUNT > 0 ORDER BY f.PENDING_AMOUNT DESC";
        List<Fee> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next())
                list.add(mapRow(rs));
        } catch (SQLException e) {
            throw new DatabaseException("Failed to load pending fee list.", e.getErrorCode(), e);
        }
        return list;
    }

    public List<Fee> findAll(Connection conn) throws DatabaseException {
        String sql = "SELECT f.*, s.NAME AS STUDENT_NAME FROM FEES f " +
                "JOIN STUDENTS s ON f.STUDENT_ID = s.STUDENT_ID ORDER BY s.NAME";
        List<Fee> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next())
                list.add(mapRow(rs));
        } catch (SQLException e) {
            throw new DatabaseException("Failed to load fee list.", e.getErrorCode(), e);
        }
        return list;
    }
}
