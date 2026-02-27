package com.newsaggregator.service;

import com.newsaggregator.model.User;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * AuthService — handles user registration and login.
 *
 * Passwords are one-way hashed using SHA-256 before any database interaction.
 * The raw password is never stored or compared directly.
 */
public class AuthService {

    private final DatabaseService dbService;

    /**
     * @param dbService the shared {@link DatabaseService} singleton
     */
    public AuthService(DatabaseService dbService) {
        this.dbService = dbService;
    }

    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Registers a new user.
     *
     * <ol>
     *   <li>Hashes the plain-text password with SHA-256.</li>
     *   <li>Delegates INSERT to {@link DatabaseService#createUser}.</li>
     * </ol>
     *
     * @param username desired login name (must be unique)
     * @param password plain-text password (hashed before storage)
     * @param email    e-mail address (must be unique)
     * @return {@code true} on success, {@code false} if username/email is taken
     */
    public boolean register(String username, String password, String email) {
        if (username == null || username.isBlank()) {
            System.out.println("[Auth] Username cannot be empty.");
            return false;
        }
        if (password == null || password.length() < 6) {
            System.out.println("[Auth] Password must be at least 6 characters.");
            return false;
        }
        String hash = hashPassword(password);
        return dbService.createUser(username.trim(), hash, email.trim());
    }

    /**
     * Authenticates a user.
     *
     * <ol>
     *   <li>Looks up the user record by username.</li>
     *   <li>Hashes the supplied password and compares with the stored digest.</li>
     * </ol>
     *
     * @param username the login name
     * @param password the plain-text password to verify
     * @return the matching {@link User} object, or {@code null} on failure
     */
    public User login(String username, String password) {
        User user = dbService.findUserByUsername(username.trim());
        if (user == null) {
            return null; // User not found
        }

        String hash = hashPassword(password);
        if (hash.equals(user.getPasswordHash())) {
            return user; // Credentials match
        }
        return null; // Wrong password
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Private helpers
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Produces a lowercase hexadecimal SHA-256 digest of the input string.
     *
     * @param password raw password string
     * @return 64-character hex string
     * @throws RuntimeException if SHA-256 is unavailable (should never happen on JVM)
     */
    private String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(password.getBytes(StandardCharsets.UTF_8));

            // Convert byte array → lowercase hex string
            StringBuilder sb = new StringBuilder();
            for (byte b : hashBytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();

        } catch (NoSuchAlgorithmException e) {
            // SHA-256 is guaranteed by the Java spec — this branch is unreachable
            throw new RuntimeException("[Auth] SHA-256 algorithm not available.", e);
        }
    }
}
