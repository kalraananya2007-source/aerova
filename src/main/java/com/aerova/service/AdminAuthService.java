package com.aerova.service;

import com.aerova.util.DatabaseConnection;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Arrays;

/** Handles first-time admin setup and secure password verification. */
public class AdminAuthService {
    private static final int SALT_LENGTH = 16;
    private static final int HASH_LENGTH = 32;
    private static final int ITERATIONS = 120_000;
    private static final SecureRandom RANDOM = new SecureRandom();

    public boolean hasAdminAccount() throws SQLException {
        String sql = "SELECT COUNT(*) FROM admin_users";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            return result.next() && result.getInt(1) > 0;
        }
    }

    public boolean createFirstAdmin(String username, char[] password)
            throws SQLException {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Username cannot be empty.");
        }
        validatePassword(password);

        if (hasAdminAccount()) {
            return false;
        }

        byte[] salt = new byte[SALT_LENGTH];
        RANDOM.nextBytes(salt);
        byte[] hash = hashPassword(password, salt);

        String sql = "INSERT INTO admin_users "
                + "(username, password_salt, password_hash) VALUES (?, ?, ?)";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username.trim());
            statement.setBytes(2, salt);
            statement.setBytes(3, hash);
            return statement.executeUpdate() == 1;
        } finally {
            Arrays.fill(password, '\0');
        }
    }

    public boolean authenticate(String username, char[] password)
            throws SQLException {
        String sql = "SELECT password_salt, password_hash "
                + "FROM admin_users WHERE username = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username == null ? "" : username.trim());
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    return false;
                }
                byte[] salt = result.getBytes("password_salt");
                byte[] storedHash = result.getBytes("password_hash");
                byte[] enteredHash = hashPassword(password, salt);
                return MessageDigest.isEqual(storedHash, enteredHash);
            }
        } finally {
            if (password != null) {
                Arrays.fill(password, '\0');
            }
        }
    }

    private static void validatePassword(char[] password) {
        if (password == null || password.length < 8) {
            throw new IllegalArgumentException(
                    "Password must contain at least 8 characters.");
        }
    }

    private static byte[] hashPassword(char[] password, byte[] salt) {
        PBEKeySpec spec = new PBEKeySpec(password, salt, ITERATIONS,
                HASH_LENGTH * 8);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(spec).getEncoded();
        } catch (Exception exception) {
            throw new IllegalStateException("Password hashing is unavailable.",
                    exception);
        } finally {
            spec.clearPassword();
        }
    }
}
