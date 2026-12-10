package auth;

import database.DBconnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public final class UserManagementService {

    public static final String DUPLICATE_MESSAGE = "That username is already in use.";
    public static final String REGISTRATION_SUCCESS_MESSAGE =
            "Registration submitted successfully. Your account is pending administrator approval. "
            + "You will be able to log in once your account has been approved.";

    private UserManagementService() {
    }

    public static int registerPublicAccount(String username, char[] password)
            throws SQLException, DuplicateUsernameException {
        String normalizedUsername = AccountValidation.normalizeUsername(username);
        char[] normalizedPassword = AccountValidation.normalizePassword(password);
        try {
            return insertAccount(normalizedUsername, normalizedPassword,
                    UserRole.STAFF, AccountStatus.PENDING, null);
        } finally {
            Arrays.fill(normalizedPassword, '\0');
        }
    }

    public static int createStaffAccount(UserSession session, String username, char[] password)
            throws SQLException, DuplicateUsernameException {
        requireAdmin(session);
        String normalizedUsername = AccountValidation.normalizeUsername(username);
        char[] normalizedPassword = AccountValidation.normalizePassword(password);
        try {
            return insertAccount(normalizedUsername, normalizedPassword,
                    UserRole.STAFF, AccountStatus.ACTIVE, session);
        } finally {
            Arrays.fill(normalizedPassword, '\0');
        }
    }

    public static List<UserAccount> listAccounts(UserSession session, String search, AccountStatus status)
            throws SQLException {
        requireAdmin(session);
        String normalizedSearch = search == null ? "" : search.trim();
        String statusValue = status == null ? null : status.name();
        String sql = "SELECT u.id, u.username, u.role, u.account_status, u.is_active, u.created_at, "
                + "r.username AS reviewed_by, u.reviewed_at, u.review_note "
                + "FROM users u LEFT JOIN users r ON r.id = u.reviewed_by "
                + "WHERE (? = '' OR u.username LIKE CONCAT('%', ?, '%')) "
                + "AND (? IS NULL OR u.account_status = ?) "
                + "ORDER BY FIELD(u.account_status, 'PENDING', 'ACTIVE', 'REJECTED', 'DEACTIVATED'), u.id";

        Connection connection = DBconnection.getConnection();
        if (connection == null) {
            throw new SQLException("The database connection is unavailable.");
        }
        try (Connection conn = connection;
             PreparedStatement statement = conn.prepareStatement(sql)) {
            requireStage14Schema(conn);
            statement.setString(1, normalizedSearch);
            statement.setString(2, normalizedSearch);
            statement.setString(3, statusValue);
            statement.setString(4, statusValue);
            List<UserAccount> accounts = new ArrayList<UserAccount>();
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    accounts.add(readAccount(result));
                }
            }
            return accounts;
        }
    }

    public static UserAccount getAccount(UserSession session, int userId) throws SQLException {
        requireAdmin(session);
        String sql = "SELECT u.id, u.username, u.role, u.account_status, u.is_active, u.created_at, "
                + "r.username AS reviewed_by, u.reviewed_at, u.review_note "
                + "FROM users u LEFT JOIN users r ON r.id = u.reviewed_by WHERE u.id = ?";

        Connection connection = DBconnection.getConnection();
        if (connection == null) {
            throw new SQLException("The database connection is unavailable.");
        }
        try (Connection conn = connection;
             PreparedStatement statement = conn.prepareStatement(sql)) {
            requireStage14Schema(conn);
            statement.setInt(1, userId);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? readAccount(result) : null;
            }
        }
    }

    public static boolean approveRegistration(UserSession session, int userId, String note) throws SQLException {
        requireAdmin(session);
        return decidePending(session, userId, note, true);
    }

    public static boolean rejectRegistration(UserSession session, int userId, String note) throws SQLException {
        requireAdmin(session);
        return decidePending(session, userId, note, false);
    }

    public static boolean updateUsername(UserSession session, int userId, String newUsername)
            throws SQLException, DuplicateUsernameException {
        requireAdmin(session);
        String normalizedUsername = AccountValidation.normalizeUsername(newUsername);

        Connection connection = DBconnection.getConnection();
        if (connection == null) {
            throw new SQLException("The database connection is unavailable.");
        }
        boolean previousAutoCommit = connection.getAutoCommit();
        try (Connection conn = connection) {
            requireStage14Schema(conn);
            conn.setAutoCommit(false);
            try (PreparedStatement statement = conn.prepareStatement(
                    "SELECT role, username FROM users WHERE id = ? FOR UPDATE")) {
                statement.setInt(1, userId);
                try (ResultSet result = statement.executeQuery()) {
                    if (!result.next()) {
                        conn.rollback();
                        return false;
                    }
                    UserRole role = UserRole.fromDatabase(result.getString("role"));
                    if (role != UserRole.STAFF) {
                        throw new IllegalStateException("Administrator accounts cannot be modified in this module.");
                    }
                    if (normalizedUsername.equals(result.getString("username"))) {
                        conn.commit();
                        return true;
                    }
                }
            }
            if (usernameExists(conn, normalizedUsername)) {
                throw new DuplicateUsernameException(DUPLICATE_MESSAGE);
            }
            int updated;
            try (PreparedStatement statement = conn.prepareStatement(
                    "UPDATE users SET username = ? WHERE id = ? AND role = 'STAFF'")) {
                statement.setString(1, normalizedUsername);
                statement.setInt(2, userId);
                updated = statement.executeUpdate();
            }
            if (updated != 1) {
                conn.rollback();
                return false;
            }
            conn.commit();
            return true;
        } catch (SQLIntegrityConstraintViolationException exception) {
            rollbackQuietly(connection);
            throw new DuplicateUsernameException(DUPLICATE_MESSAGE);
        } catch (SQLException | RuntimeException exception) {
            rollbackQuietly(connection);
            throw exception;
        } finally {
            restoreAutoCommit(connection, previousAutoCommit);
        }
    }

    public static boolean deactivateAccount(UserSession session, int userId, String note) throws SQLException {
        requireAdmin(session);
        if (userId == session.getUserId()) {
            throw new IllegalStateException("You cannot deactivate the currently signed-in administrator.");
        }
        return changeStaffStatus(session, userId, AccountStatus.DEACTIVATED, note,
                "Account deactivated by administrator.");
    }

    public static boolean reactivateAccount(UserSession session, int userId, String note) throws SQLException {
        requireAdmin(session);
        return changeStaffStatus(session, userId, AccountStatus.ACTIVE, note,
                "Account reactivated by administrator.");
    }

    private static boolean decidePending(UserSession session, int userId, String note, boolean approve)
            throws SQLException {
        String targetStatus = approve ? "ACTIVE" : "REJECTED";
        String decisionNote = reviewNote(note);
        Connection connection = DBconnection.getConnection();
        if (connection == null) {
            throw new SQLException("The database connection is unavailable.");
        }
        boolean previousAutoCommit = connection.getAutoCommit();
        try (Connection conn = connection) {
            requireStage14Schema(conn);
            conn.setAutoCommit(false);
            try (PreparedStatement statement = conn.prepareStatement(
                    "SELECT role, account_status FROM users WHERE id = ? FOR UPDATE")) {
                statement.setInt(1, userId);
                try (ResultSet result = statement.executeQuery()) {
                    if (!result.next()) {
                        conn.rollback();
                        return false;
                    }
                    UserRole role = UserRole.fromDatabase(result.getString("role"));
                    AccountStatus current = AccountStatus.fromDatabase(result.getString("account_status"));
                    if (role != UserRole.STAFF || current != AccountStatus.PENDING) {
                        throw new IllegalStateException("Only pending STAFF registrations can be decided.");
                    }
                }
            }
            int updated;
            try (PreparedStatement statement = conn.prepareStatement(
                    "UPDATE users SET account_status = ?, is_active = ?, reviewed_by = ?, "
                    + "reviewed_at = CURRENT_TIMESTAMP, review_note = ? "
                    + "WHERE id = ? AND role = 'STAFF' AND account_status = 'PENDING'")) {
                statement.setString(1, targetStatus);
                statement.setInt(2, approve ? 1 : 0);
                statement.setInt(3, session.getUserId());
                statement.setString(4, decisionNote);
                statement.setInt(5, userId);
                updated = statement.executeUpdate();
            }
            if (updated != 1) {
                conn.rollback();
                return false;
            }
            conn.commit();
            return true;
        } catch (SQLException | RuntimeException exception) {
            rollbackQuietly(connection);
            throw exception;
        } finally {
            restoreAutoCommit(connection, previousAutoCommit);
        }
    }

    private static boolean changeStaffStatus(UserSession session, int userId, AccountStatus target,
            String note, String defaultNote) throws SQLException {
        Connection connection = DBconnection.getConnection();
        if (connection == null) {
            throw new SQLException("The database connection is unavailable.");
        }
        boolean previousAutoCommit = connection.getAutoCommit();
        try (Connection conn = connection) {
            requireStage14Schema(conn);
            conn.setAutoCommit(false);
            AccountStatus current;
            try (PreparedStatement statement = conn.prepareStatement(
                    "SELECT role, account_status FROM users WHERE id = ? FOR UPDATE")) {
                statement.setInt(1, userId);
                try (ResultSet result = statement.executeQuery()) {
                    if (!result.next()) {
                        conn.rollback();
                        return false;
                    }
                    UserRole role = UserRole.fromDatabase(result.getString("role"));
                    current = AccountStatus.fromDatabase(result.getString("account_status"));
                    if (role != UserRole.STAFF) {
                        throw new IllegalStateException("Administrator accounts cannot be modified in this module.");
                    }
                }
            }
            boolean validTransition = (target == AccountStatus.DEACTIVATED && current == AccountStatus.ACTIVE)
                    || (target == AccountStatus.ACTIVE && current == AccountStatus.DEACTIVATED);
            if (!validTransition) {
                throw new IllegalStateException("This account status cannot be changed to " + target.name() + ".");
            }
            int updated;
            try (PreparedStatement statement = conn.prepareStatement(
                    "UPDATE users SET account_status = ?, is_active = ?, reviewed_by = ?, "
                    + "reviewed_at = CURRENT_TIMESTAMP, review_note = ? "
                    + "WHERE id = ? AND role = 'STAFF' AND account_status = ?")) {
                statement.setString(1, target.name());
                statement.setInt(2, target.canLogin() ? 1 : 0);
                statement.setInt(3, session.getUserId());
                String resolvedNote = reviewNote(note) == null ? defaultNote : reviewNote(note);
                statement.setString(4, resolvedNote);
                statement.setInt(5, userId);
                statement.setString(6, current.name());
                updated = statement.executeUpdate();
            }
            if (updated != 1) {
                conn.rollback();
                return false;
            }
            conn.commit();
            return true;
        } catch (SQLException | RuntimeException exception) {
            rollbackQuietly(connection);
            throw exception;
        } finally {
            restoreAutoCommit(connection, previousAutoCommit);
        }
    }

    private static int insertAccount(String username, char[] password, UserRole role,
            AccountStatus status, UserSession admin) throws SQLException, DuplicateUsernameException {
        Connection connection = DBconnection.getConnection();
        if (connection == null) {
            throw new SQLException("The database connection is unavailable.");
        }
        boolean previousAutoCommit = connection.getAutoCommit();
        try (Connection conn = connection) {
            boolean hasStatusColumn = accountStatusColumnExists(conn);
            if (status == AccountStatus.PENDING && !hasStatusColumn) {
                throw new SQLException("Stage 14 account_status migration is required before public registration can be used.");
            }
            conn.setAutoCommit(false);
            if (usernameExists(conn, username)) {
                throw new DuplicateUsernameException(DUPLICATE_MESSAGE);
            }

            String sql = hasStatusColumn
                    ? "INSERT INTO users (username, password, role, is_active, account_status) VALUES (?, ?, ?, ?, ?)"
                    : "INSERT INTO users (username, password, role, is_active) VALUES (?, ?, ?, ?)";
            int generatedId;
            try (PreparedStatement statement = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                statement.setString(1, username);
                statement.setString(2, new String(password));
                statement.setString(3, role.name());
                statement.setInt(4, status.canLogin() ? 1 : 0);
                if (hasStatusColumn) {
                    statement.setString(5, status.name());
                }
                if (statement.executeUpdate() != 1) {
                    throw new SQLException("No account was created.");
                }
                try (ResultSet keys = statement.getGeneratedKeys()) {
                    generatedId = keys.next() ? keys.getInt(1) : 0;
                }
            }
            if (admin != null && hasStatusColumn) {
                try (PreparedStatement statement = conn.prepareStatement(
                        "UPDATE users SET reviewed_by = ?, reviewed_at = CURRENT_TIMESTAMP, "
                        + "review_note = ? WHERE id = ?")) {
                    statement.setInt(1, admin.getUserId());
                    statement.setString(2, "Created by administrator.");
                    statement.setInt(3, generatedId);
                    statement.executeUpdate();
                }
            }
            conn.commit();
            return generatedId;
        } catch (SQLIntegrityConstraintViolationException exception) {
            rollbackQuietly(connection);
            throw new DuplicateUsernameException(DUPLICATE_MESSAGE);
        } catch (SQLException | RuntimeException exception) {
            rollbackQuietly(connection);
            throw exception;
        } finally {
            restoreAutoCommit(connection, previousAutoCommit);
        }
    }

    private static boolean usernameExists(Connection connection, String username) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT 1 FROM users WHERE username = ? LIMIT 1")) {
            statement.setString(1, username);
            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }
        }
    }

    private static void requireAdmin(UserSession session) {
        if (!SessionGuard.isValidSession(session)) {
            throw new SecurityException("An active sign-in is required.");
        }
        if (!AuthorizationService.isAllowed(session, Permission.USER_MANAGEMENT)) {
            throw new SecurityException("Your account does not have permission to manage users.");
        }
    }

    private static void requireStage14Schema(Connection connection) throws SQLException {
        if (!accountStatusColumnExists(connection)) {
            throw new SQLException("Stage 14 account_status migration is required for user management.");
        }
    }

    private static boolean accountStatusColumnExists(Connection connection) throws SQLException {
        try (ResultSet columns = connection.getMetaData().getColumns(
                connection.getCatalog(), null, "USERS", "ACCOUNT_STATUS")) {
            return columns.next();
        }
    }

    private static UserAccount readAccount(ResultSet result) throws SQLException {
        return new UserAccount(
                result.getInt("id"),
                result.getString("username"),
                UserRole.fromDatabase(result.getString("role")),
                AccountStatus.fromDatabase(result.getString("account_status")),
                result.getBoolean("is_active"),
                result.getTimestamp("created_at"),
                result.getString("reviewed_by"),
                result.getTimestamp("reviewed_at"),
                result.getString("review_note"));
    }

    private static String reviewNote(String note) {
        if (note == null || note.trim().isEmpty()) {
            return null;
        }
        String normalized = note.trim();
        return normalized.length() > 255 ? normalized.substring(0, 255) : normalized;
    }

    private static void rollbackQuietly(Connection connection) {
        try {
            connection.rollback();
        } catch (SQLException ignored) {
        }
    }

    private static void restoreAutoCommit(Connection connection, boolean previousAutoCommit) {
        try {
            connection.setAutoCommit(previousAutoCommit);
        } catch (SQLException ignored) {
        }
    }

    public static final class UserAccount {
        private final int id;
        private final String username;
        private final UserRole role;
        private final AccountStatus status;
        private final boolean active;
        private final Timestamp createdAt;
        private final String reviewedBy;
        private final Timestamp reviewedAt;
        private final String reviewNote;

        private UserAccount(int id, String username, UserRole role, AccountStatus status, boolean active,
                Timestamp createdAt, String reviewedBy, Timestamp reviewedAt, String reviewNote) {
            this.id = id;
            this.username = username;
            this.role = role;
            this.status = status;
            this.active = active;
            this.createdAt = createdAt;
            this.reviewedBy = reviewedBy;
            this.reviewedAt = reviewedAt;
            this.reviewNote = reviewNote;
        }

        public int getId() {
            return id;
        }

        public String getUsername() {
            return username;
        }

        public UserRole getRole() {
            return role;
        }

        public AccountStatus getStatus() {
            return status;
        }

        public boolean isActive() {
            return active;
        }

        public Timestamp getCreatedAt() {
            return createdAt;
        }

        public String getReviewedBy() {
            return reviewedBy;
        }

        public Timestamp getReviewedAt() {
            return reviewedAt;
        }

        public String getReviewNote() {
            return reviewNote;
        }
    }
}
