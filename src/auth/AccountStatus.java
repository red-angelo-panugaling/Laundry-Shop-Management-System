package auth;

public enum AccountStatus {
    PENDING,
    ACTIVE,
    REJECTED,
    DEACTIVATED;

    public static AccountStatus fromDatabase(String value) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("Account status is missing.");
        }
        return valueOf(value.trim().toUpperCase(java.util.Locale.ROOT));
    }

    public boolean canLogin() {
        return this == ACTIVE;
    }
}
