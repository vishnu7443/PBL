package com.college.util;

import java.time.LocalDate;
import java.util.regex.Pattern;

/**
 * Centralized input validation utility.
 * All methods throw ValidationException with clear user-facing messages.
 */
public class ValidationUtil {

    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[\\w.+\\-]+@[a-zA-Z0-9.\\-]+\\.[a-zA-Z]{2,}$");

    private static final Pattern PHONE_PATTERN = Pattern.compile("^[6-9]\\d{9}$"); // Indian 10-digit mobile number

    private ValidationUtil() {
    }

    // ── Field presence ────────────────────────────────────────
    public static void requireNonEmpty(String value, String fieldName)
            throws com.college.exception.ValidationException {
        if (value == null || value.trim().isEmpty())
            throw new com.college.exception.ValidationException(fieldName,
                    fieldName + " is required and cannot be empty.");
    }

    // ── Email ─────────────────────────────────────────────────
    public static void validateEmail(String email)
            throws com.college.exception.ValidationException {
        requireNonEmpty(email, "Email");
        if (!EMAIL_PATTERN.matcher(email.trim()).matches())
            throw new com.college.exception.ValidationException("Email",
                    "Please enter a valid email address (e.g. user@domain.com).");
    }

    // ── Phone ─────────────────────────────────────────────────
    public static void validatePhone(String phone)
            throws com.college.exception.ValidationException {
        requireNonEmpty(phone, "Phone");
        if (!PHONE_PATTERN.matcher(phone.trim()).matches())
            throw new com.college.exception.ValidationException("Phone",
                    "Phone number must be a valid 10-digit Indian mobile number.");
    }

    // ── Marks ─────────────────────────────────────────────────
    public static void validateMarks(int value, String fieldName)
            throws com.college.exception.ValidationException {
        if (value < 0 || value > 50)
            throw new com.college.exception.ValidationException(fieldName,
                    fieldName + " must be between 0 and 50.");
    }

    // ── Fee amount ────────────────────────────────────────────
    public static void validateAmount(double amount)
            throws com.college.exception.ValidationException {
        if (amount <= 0)
            throw new com.college.exception.ValidationException("Amount",
                    "Fee amount must be a positive number.");
    }

    // ── Date of birth ─────────────────────────────────────────
    public static void validateDOB(LocalDate dob)
            throws com.college.exception.ValidationException {
        if (dob == null)
            throw new com.college.exception.ValidationException("Date of Birth",
                    "Date of Birth is required.");
        if (dob.isAfter(LocalDate.now()))
            throw new com.college.exception.ValidationException("Date of Birth",
                    "Date of Birth cannot be a future date.");
        if (dob.isAfter(LocalDate.now().minusYears(10)))
            throw new com.college.exception.ValidationException("Date of Birth",
                    "Date of Birth seems invalid (too recent).");
    }

    // ── ID positive ───────────────────────────────────────────
    public static void requirePositiveId(int id, String fieldName)
            throws com.college.exception.ValidationException {
        if (id <= 0)
            throw new com.college.exception.ValidationException(fieldName,
                    "Please select a valid " + fieldName + ".");
    }

    // ── Integer parse helper ──────────────────────────────────
    public static int parseIntField(String value, String fieldName)
            throws com.college.exception.ValidationException {
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            throw new com.college.exception.ValidationException(fieldName,
                    fieldName + " must be a whole number.");
        }
    }

    // ── Double parse helper ───────────────────────────────────
    public static double parseDoubleField(String value, String fieldName)
            throws com.college.exception.ValidationException {
        try {
            return Double.parseDouble(value.trim());
        } catch (NumberFormatException e) {
            throw new com.college.exception.ValidationException(fieldName,
                    fieldName + " must be a numeric value.");
        }
    }
}
