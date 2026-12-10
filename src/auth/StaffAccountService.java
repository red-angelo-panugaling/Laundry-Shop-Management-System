package auth;

import java.sql.SQLException;

public final class StaffAccountService {

    public static final String DUPLICATE_MESSAGE = UserManagementService.DUPLICATE_MESSAGE;

    private StaffAccountService() {
    }

    public static void createStaffAccount(UserSession session, String username, char[] password)
            throws SQLException, DuplicateUsernameException {
        try {
            UserManagementService.createStaffAccount(session, username, password);
        } catch (auth.DuplicateUsernameException exception) {
            throw new DuplicateUsernameException(exception.getMessage());
        }
    }

    public static final class DuplicateUsernameException extends auth.DuplicateUsernameException {

        public DuplicateUsernameException(String message) {
            super(message);
        }
    }
}
