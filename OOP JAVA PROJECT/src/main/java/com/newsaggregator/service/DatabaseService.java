package com.newsaggregator.service;

import com.newsaggregator.model.User;
import com.newsaggregator.model.UserPreference;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DatabaseService — singleton data-access layer.
 *
 * Responsibilities:
 *  - Provide a single JDBC connection to the MySQL 'news_aggregator' schema.
 *  - CRUD operations for Users and UserPreferences.
 *
 * ⚠  CONFIGURATION REQUIRED: update the four constants below before running.
 */
public class DatabaseService {

    // ── Database configuration ────────────────────────────────────────────────
    private static final String DB_URL      = "jdbc:mysql://localhost:3306/news_aggregator"
                                            + "?useSSL=false&serverTimezone=UTC"
                                            + "&allowPublicKeyRetrieval=true";
    private static final String DB_USER     = "root";       // ← change if needed
    private static final String DB_PASSWORD = "yourpassword"; // ← change to your MySQL password

    // ── Singleton instance ────────────────────────────────────────────────────
    private static DatabaseService instance;
    private Connection connection;

    /** Private constructor — load MySQL driver and open one persistent connection. */
    private DatabaseService() {
        try {
            // Force-load the driver (needed with some fat-jar setups)
            Class.forName("com.mysql.cj.jdbc.Driver");
            connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
            System.out.println("[DB] Connected to MySQL successfully.");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("[DB] MySQL JDBC driver not found. "
                    + "Ensure the JAR is on the classpath.", e);
        } catch (SQLException e) {
            throw new RuntimeException("[DB] Failed to connect to MySQL: "
                    + e.getMessage(), e);
        }
    }

    /**
     * Returns the singleton DatabaseService instance, creating it on first call.
     *
     * @return the shared DatabaseService
     */
    public static synchronized DatabaseService getInstance() {
        if (instance == null) {
            instance = new DatabaseService();
        }
        return instance;
    }

    /** Returns the underlying JDBC connection (used by other services if needed). */
    public Connection getConnection() {
        return connection;
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  USER OPERATIONS
    // ═════════════════════════════════════════════════════════════════════════

    /**
     * Inserts a new user into the 'users' table.
     *
     * @param username     unique username
     * @param passwordHash SHA-256 hex digest of the raw password
     * @param email        unique e-mail address
     * @return true if the INSERT succeeded, false if username/email already exists
     * @throws RuntimeException on unexpected SQL errors
     */
    public boolean createUser(String username, String passwordHash, String email) {
        final String sql = "INSERT INTO users (username, password_hash, email) VALUES (?, ?, ?)";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, passwordHash);
            ps.setString(3, email);
            ps.executeUpdate();
            return true;
        } catch (SQLIntegrityConstraintViolationException e) {
            // Duplicate username or email
            return false;
        } catch (SQLException e) {
            throw new RuntimeException("[DB] createUser failed: " + e.getMessage(), e);
        }
    }

    /**
     * Looks up a user by username.
     *
     * @param username the login name to search for
     * @return a populated {@link User} object, or {@code null} if not found
     */
    public User findUserByUsername(String username) {
        final String sql = "SELECT id, username, password_hash, email "
                         + "FROM users WHERE username = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, username);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new User(
                        rs.getInt("id"),
                        rs.getString("username"),
                        rs.getString("password_hash"),
                        rs.getString("email")
                    );
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("[DB] findUserByUsername failed: " + e.getMessage(), e);
        }
        return null;
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  PREFERENCE OPERATIONS
    // ═════════════════════════════════════════════════════════════════════════

    /**
     * Adds a category preference for a user if it does not already exist.
     *
     * @param userId   the user's database ID
     * @param category a valid NewsAPI category string (e.g. "technology")
     * @return true if inserted, false if the preference already existed
     */
    public boolean savePreference(int userId, String category) {
        final String sql = "INSERT INTO preferences (user_id, category) VALUES (?, ?)";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, category);
            ps.executeUpdate();
            return true;
        } catch (SQLIntegrityConstraintViolationException e) {
            // UNIQUE constraint violation — preference already added
            return false;
        } catch (SQLException e) {
            throw new RuntimeException("[DB] savePreference failed: " + e.getMessage(), e);
        }
    }

    /**
     * Retrieves all category preferences stored for a given user.
     *
     * @param userId the user's database ID
     * @return list of {@link UserPreference}; empty if none are saved
     */
    public List<UserPreference> getUserPreferences(int userId) {
        final String sql = "SELECT id, user_id, category FROM preferences WHERE user_id = ?";
        List<UserPreference> prefs = new ArrayList<>();

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    prefs.add(new UserPreference(
                        rs.getInt("id"),
                        rs.getInt("user_id"),
                        rs.getString("category")
                    ));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("[DB] getUserPreferences failed: " + e.getMessage(), e);
        }
        return prefs;
    }

    /**
     * Removes a specific category preference for a user.
     *
     * @param userId   the user's database ID
     * @param category the category to remove
     * @return true if a row was deleted, false if no matching preference was found
     */
    public boolean deletePreference(int userId, String category) {
        final String sql = "DELETE FROM preferences WHERE user_id = ? AND category = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, category);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("[DB] deletePreference failed: " + e.getMessage(), e);
        }
    }

    /** Closes the JDBC connection gracefully (call on application shutdown). */
    public void closeConnection() {
        if (connection != null) {
            try {
                connection.close();
                System.out.println("[DB] Connection closed.");
            } catch (SQLException e) {
                System.err.println("[DB] Error closing connection: " + e.getMessage());
            }
        }
    }
}
