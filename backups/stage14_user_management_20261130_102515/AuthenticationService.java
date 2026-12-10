package auth;

import database.DBconnection;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/** Authenticates an account and creates a session from its database identity. */
public class AuthenticationService {

    public UserSession authenticate(String username, char[] password) throws SQLException {
        if (username == null || username.trim().isEmpty() || password == null || password.length == 0) {
            return null;
        }

        Connection connection = DBconnection.getConnection();
        if (connection == null) {
            throw new SQLException("The database connection is unavailable.");
        }

        String sql = "SELECT id, username, password, role, is_active FROM users WHERE username = ?";
        try (Connection conn = connection;
             PreparedStatement statement = conn.prepareStatement(sql)) {
            statement.setString(1, username.trim());
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    return null;
                }

                String storedPassword = result.getString("password");
                if (!passwordMatches(password, storedPassword)) {
                    return null;
                }

                boolean active = result.getBoolean("is_active");
                if (!active) {
                    return null;
                }

                String roleValue = result.getString("role");
                if (roleValue == null || roleValue.trim().isEmpty()) {
                    throw new SQLException("This account has no assigned role. Contact an administrator.");
                }

                final UserRole role;
                try {
                    role = UserRole.fromDatabase(roleValue);
                } catch (IllegalArgumentException ex) {
                    throw new SQLException("This account has an invalid role and cannot be used.", ex);
                }

                return new UserSession(result.getInt("id"), result.getString("username"), role, active);
            }
        } catch (SQLException ex) {
            if (isMissingRbacColumn(ex)) {
                throw new RbacSchemaNotReadyException(ex);
            }
            throw ex;
        }
    }

    private boolean passwordMatches(char[] suppliedPassword, String storedPassword) {
        if (storedPassword == null) {
            return false;
        }

        // Preserve the current application's trimmed plaintext credential behavior
        // until the separately planned password-hashing migration is approved.
        char[] normalized = new String(suppliedPassword).trim().toCharArray();
        try {
            byte[] suppliedBytes = new String(normalized).getBytes(StandardCharsets.UTF_8);
            byte[] storedBytes = storedPassword.getBytes(StandardCharsets.UTF_8);
            return MessageDigest.isEqual(suppliedBytes, storedBytes);
        } finally {
            java.util.Arrays.fill(normalized, '\0');
        }
    }

    private boolean isMissingRbacColumn(SQLException exception) {
        SQLException current = exception;
        while (current != null) {
            if (current.getErrorCode() == 1054 || "42S22".equals(current.getSQLState())) {
                return true;
            }
            current = current.getNextException();
        }
        return false;
    }

    public static final class RbacSchemaNotReadyException extends SQLException {

        public RbacSchemaNotReadyException(SQLException cause) {
            super("RBAC database migration is required. The users table must contain role and is_active columns.", cause);
        }
    }
}
