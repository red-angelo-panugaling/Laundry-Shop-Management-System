package auth;

import java.sql.SQLException;

public final class AccountStatusException extends SQLException {

    private final AccountStatus status;

    public AccountStatusException(AccountStatus status, String message) {
        super(message);
        this.status = status;
    }

    public AccountStatus getStatus() {
        return status;
    }
}
