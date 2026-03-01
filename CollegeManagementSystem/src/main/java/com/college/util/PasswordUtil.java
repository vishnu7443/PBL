package com.college.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Utility for SHA-256 password hashing.
 */
public class PasswordUtil {

    private PasswordUtil() {
    }

    /**
     * Returns the SHA-256 hex digest of the given plain-text password.
     */
    public static String hashPassword(String plainText) {
        if (plainText == null || plainText.isEmpty())
            throw new IllegalArgumentException("Password must not be blank.");
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(plainText.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(hash.length * 2);
            for (byte b : hash)
                sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 algorithm not available.", e);
        }
    }

    /**
     * Verifies plain-text against a stored hash.
     */
    public static boolean verify(String plainText, String storedHash) {
        return hashPassword(plainText).equalsIgnoreCase(storedHash);
    }
}
