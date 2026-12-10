package auth;

import database.DBconnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.Arrays;

public final class StaffAccountService {

    private static final String DUPLICATE_MESSAGE = "Username already exists.";

    private StaffAccountService() {
    }

    public static void createStaffAccount(UserSession session, String username, char[] password)
            throws SQLException, DuplicateUsernameException {
        if (!SessionGuard.isValidSession(session)) {
            throw new SecurityException("An active sign-in is required.");
        }
        if (!AuthorizationService.isAllowed(session, Permission.USER_MANAGEMENT)) {
            throw new SecurityException("Your account does not have permission to create staff accounts.");
        }
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Username is required.");
        }

        String normalizedUsername = username.trim();
        if (normalizedUsername.length() > 50) {
            throw new IllegalArgumentException("Username must be 50 characters or fewer.");
        }
        if (password == null) {
            throw new IllegalArgumentException("Password is required.");
        }

        char[] normalizedPassword = new String(password).trim().toCharArray();
        try {
            if (normalizedPassword.length == 0) {
                throw new IllegalArgumentException("Password is required.");
            }
            insertStaffAccount(normalizedUsername, normalizedPassword);
        } finally {
            Arrays.fill(normalizedPassword, '\0');
        }
    }

    private static void insertStaffAccount(String username, char[] password)
            throws SQLException, DuplicateUsernameException {
        try (Connection connection = DBconnection.getConnection()) {
            if (connection == null) {
                throw new SQLException("The database connection is unavailable.");
            }

            boolean previousAutoCommit = connection.getAutoCommit();
            try {
                connection.setAutoCommit(false);
                if (usernameExists(connection, username)) {
                    throw new DuplicateUsernameException(DUPLICATE_MESSAGE);
                }

                String sql = "INSERT INTO users (username, password, role, is_active) VALUES (?, ?, 'STAFF', 1)";
                try (PreparedStatement statement = connection.prepareStatement(sql)) {
                    statement.setString(1, username);
                    statement.setString(2, new String(password));
                    if (statement.executeUpdate() != 1) {
                        throw new SQLException("No staff account was created.");
                    }
                }
                connection.commit();
            } catch (SQLException | DuplicateUsernameException exception) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackException) {
                    exception.addSuppressed(rollbackException);
                }
                if (exception instanceof SQLIntegrityConstraintViolationException) {
                    throw new DuplicateUsernameException(DUPLICATE_MESSAGE);
                }
                throw exception;
            } finally {
                connection.setAutoCommit(previousAutoCommit);
            }
        }
    }

    private static boolean usernameExists(Connection connection, String username) throws SQLException {
        String sql = "SELECT 1 FROM users WHERE username = ? LIMIT 1";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }
        }
    }

    public static final class DuplicateUsernameException extends Exception {

        public DuplicateUsernameException(String message) {
            super(message);
        }
    }
}
