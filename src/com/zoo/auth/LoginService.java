package com.zoo.auth;

// ============================================================
// LoginService.java  (package: com.zoo.auth)
//
// Singleton that authenticates users against the [User] table
// (SQL Server when available, in-memory fallback otherwise).
//
// Default admin seeded automatically:
//   username : admin
//   password : admin123
//   role     : ADMIN
//
// To add more users, insert rows directly into [User]:
//   INSERT INTO [User] (username, password_hash, role, full_name)
//   VALUES ('jdoe', <BCrypt hash>, 'STAFF', 'John Doe');
//
// Password hashing uses BCrypt via the standard
// org.mindrot.jbcrypt library (add to your classpath).
// ============================================================

import com.zoo.persistence.DatabaseManager;
import com.zoo.util.Logger;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.*;
import java.util.HashMap;
import java.util.Map;

public class LoginService {

    // ── Singleton ────────────────────────────────────────────
    private static LoginService instance;
    public static LoginService getInstance() {
        if (instance == null) instance = new LoginService();
        return instance;
    }

    // ── In-memory fallback users (used when SQL unavailable) ─
    private static final Map<String, String[]> FALLBACK_USERS = new HashMap<>();
    static {
        // password = admin123
        FALLBACK_USERS.put("admin",
            new String[]{ BCrypt.hashpw("admin123", BCrypt.gensalt()), "ADMIN" });
    }

    // ────────────────────────────────────────────────────────
    //  PUBLIC: authenticate
    // ────────────────────────────────────────────────────────
    public LoginResult authenticate(String username, String password) {
        try {
            if (DatabaseManager.getInstance().isSqlAvailable()) {
                return authenticateFromSql(username, password);
            } else {
                return authenticateFromFallback(username, password);
            }
        } catch (Exception e) {
            Logger.getInstance().info("Login error: " + e.getMessage());
            return LoginResult.failure("Login service unavailable. Please try again.");
        }
    }

    // ────────────────────────────────────────────────────────
    //  SQL authentication
    // ────────────────────────────────────────────────────────
    private LoginResult authenticateFromSql(String username, String password) {
        ensureUsersTableExists();

        String sql = "SELECT password_hash, role FROM [User] " +
                     "WHERE username = ? AND active = 1";
        try {
            Connection conn = DatabaseManager.getInstance()
                                             .getSqlStrategy()
                                             .getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, username);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        return LoginResult.failure("Invalid username or password.");
                    }
                    String hash = rs.getString("password_hash");
                    String role = rs.getString("role");

                    if (BCrypt.checkpw(password, hash)) {
                        Logger.getInstance().info("User '" + username + "' logged in (SQL).");
                        return LoginResult.success(role);
                    } else {
                        return LoginResult.failure("Invalid username or password.");
                    }
                }
            }
        } catch (SQLException e) {
            Logger.getInstance().info("SQL auth error: " + e.getMessage());
            // Fall through to in-memory fallback
            return authenticateFromFallback(username, password);
        }
    }

    // ────────────────────────────────────────────────────────
    //  In-memory fallback
    // ────────────────────────────────────────────────────────
    private LoginResult authenticateFromFallback(String username, String password) {
        String[] creds = FALLBACK_USERS.get(username);
        if (creds == null) {
            return LoginResult.failure("Invalid username or password.");
        }
        if (BCrypt.checkpw(password, creds[0])) {
            Logger.getInstance().info("User '" + username + "' logged in (fallback).");
            return LoginResult.success(creds[1]);
        }
        return LoginResult.failure("Invalid username or password.");
    }

    // ────────────────────────────────────────────────────────
    //  Ensure table + default admin exist
    // ────────────────────────────────────────────────────────
    /**
     * Creates [User] table if it doesn't exist and seeds
     * the default admin account.
     */
    public void ensureUsersTableExists() {
        try {
            Connection conn = DatabaseManager.getInstance()
                                             .getSqlStrategy()
                                             .getConnection();
            try (Statement stmt = conn.createStatement()) {

                // Create table (using brackets because 'User' is a reserved keyword)
                stmt.executeUpdate(
                    "IF OBJECT_ID('[User]','U') IS NULL " +
                    "CREATE TABLE [User] (" +
                    "  id            INT IDENTITY(1,1) PRIMARY KEY," +
                    "  username      NVARCHAR(100) NOT NULL UNIQUE," +
                    "  password_hash NVARCHAR(255) NOT NULL," +
                    "  role          NVARCHAR(50)  NOT NULL DEFAULT 'STAFF'," +
                    "  full_name     NVARCHAR(200)," +
                    "  active        BIT           NOT NULL DEFAULT 1," +
                    "  created_at    DATETIME      DEFAULT GETDATE()" +
                    ")"
                );

                // Seed default admin if table is empty
                try (ResultSet rs = stmt.executeQuery(
                        "SELECT COUNT(*) FROM [User]")) {
                    if (rs.next() && rs.getInt(1) == 0) {
                        String adminHash = BCrypt.hashpw("admin123", BCrypt.gensalt());
                        try (PreparedStatement ps = conn.prepareStatement(
                                "INSERT INTO [User] " +
                                "(username, password_hash, role, full_name) " +
                                "VALUES (?, ?, 'ADMIN', 'System Administrator')")) {
                            ps.setString(1, "admin");
                            ps.setString(2, adminHash);
                            ps.executeUpdate();
                        }
                        Logger.getInstance().info(
                            "Default admin account created (admin / admin123).");
                    }
                }
            }
        } catch (SQLException e) {
            Logger.getInstance().info(
                "Could not ensure users table: " + e.getMessage());
        }
    }

    // ────────────────────────────────────────────────────────
    //  Result value object
    // ────────────────────────────────────────────────────────
    public static class LoginResult {
        private final boolean success;
        private final String  role;
        private final String  errorMessage;

        private LoginResult(boolean success, String role, String errorMessage) {
            this.success      = success;
            this.role         = role;
            this.errorMessage = errorMessage;
        }

        public static LoginResult success(String role) {
            return new LoginResult(true, role, null);
        }
        public static LoginResult failure(String message) {
            return new LoginResult(false, null, message);
        }

        public boolean isSuccess()       { return success;      }
        public String  getRole()         { return role;         }
        public String  getErrorMessage() { return errorMessage; }
    }
}