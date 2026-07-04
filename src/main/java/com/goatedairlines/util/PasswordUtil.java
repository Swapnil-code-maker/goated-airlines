package com.goatedairlines.util;

import org.mindrot.jbcrypt.BCrypt;

/**
 * Utility class for password hashing and verification.
 *
 * This class uses BCrypt to securely hash passwords before storing
 * them in the database and to verify passwords during login.
 */
public final class PasswordUtil {

    /**
     * Private constructor to prevent instantiation.
     */
    private PasswordUtil() {
        throw new UnsupportedOperationException("Utility class cannot be instantiated.");
    }

    /**
     * Hashes a plain text password using BCrypt.
     *
     * @param plainPassword The plain text password entered by the user.
     * @return BCrypt hashed password.
     */
    public static String hashPassword(String plainPassword) {

        if (plainPassword == null || plainPassword.isBlank()) {
            throw new IllegalArgumentException("Password cannot be null or empty.");
        }

        return BCrypt.hashpw(plainPassword, BCrypt.gensalt());
    }

    /**
     * Verifies whether the entered password matches the stored BCrypt hash.
     *
     * @param plainPassword  Password entered by the user.
     * @param hashedPassword Password stored in the database.
     * @return true if passwords match, otherwise false.
     */
    public static boolean verifyPassword(String plainPassword, String hashedPassword) {

        if (plainPassword == null || hashedPassword == null) {
            return false;
        }

        return BCrypt.checkpw(plainPassword, hashedPassword);
    }

}