package auth;

import java.util.Locale;

/** The only roles supported by the application. */
public enum UserRole {
    ADMIN,
    STAFF;

    public static UserRole fromDatabase(String value) {
        if (value == null) {
            throw new IllegalArgumentException("User role is missing.");
        }
        try {
            return UserRole.valueOf(value.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Unsupported user role.", ex);
        }
    }
}
