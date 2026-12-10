package auth;

import database.DBconnection;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Locale;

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

        boolean hasStatusColumn = hasColumn(connection, "users", "account_status");
        String statusExpression = hasStatusColumn
                ? "u.account_status"
                : "'ACTIVE' AS account_status";
        String sql = "SELECT u.id, u.username, u.password, u.role, u.is_active, "
                + statusExpression + " FROM users u WHERE u.username = ?";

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
                AccountStatus status = AccountStatus.fromDatabase(result.getString("account_status"));
                if (!status.canLogin() || !active) {
                    throw blockedAccountException(status, active);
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

    private AccountStatusException blockedAccountException(AccountStatus status, boolean active) {
        if (!active) {
            return new AccountStatusException(status,
                    "This account cannot sign in. Contact an administrator.");
        }
        switch (status) {
            case PENDING:
                return new AccountStatusException(status,
                        "This account is pending administrator approval and cannot sign in yet.");
            case REJECTED:
                return new AccountStatusException(status,
                        "This account was rejected and cannot sign in. Contact an administrator.");
            case DEACTIVATED:
                return new AccountStatusException(status,
                        "This account is deactivated. Contact an administrator.");
            default:
                return new AccountStatusException(status,
                        "This account cannot sign in. Contact an administrator.");
        }
    }

    private boolean hasColumn(Connection connection, String table, String column) throws SQLException {
        try (ResultSet columns = connection.getMetaData().getColumns(
                connection.getCatalog(), null,
                table.toUpperCase(Locale.ROOT), column.toUpperCase(Locale.ROOT))) {
            return columns.next();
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

    public static boolean isCurrentlyAuthorized(UserSession session) {
        if (session == null || !session.isValid()) {
            return false;
        }
        Connection connection = DBconnection.getConnection();
        if (connection == null) {
            return session.isValid();
        }

        AuthenticationService service = new AuthenticationService();
        try (Connection conn = connection) {
            boolean hasStatusColumn = service.hasColumn(conn, "users", "account_status");
            String statusExpression = hasStatusColumn
                    ? "u.account_status"
                    : "'ACTIVE' AS account_status";
            try (PreparedStatement statement = conn.prepareStatement(
                    "SELECT u.is_active, " + statusExpression + " FROM users u WHERE u.id = ?")) {
                statement.setInt(1, session.getUserId());
                try (ResultSet result = statement.executeQuery()) {
                    if (!result.next() || !result.getBoolean("is_active")) {
                        return false;
                    }
                    AccountStatus status = AccountStatus.fromDatabase(result.getString("account_status"));
                    return status.canLogin();
                }
            }
        } catch (SQLException | RuntimeException exception) {
            return session.isValid();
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
