package auth;

import java.util.Arrays;
import java.util.regex.Pattern;

public final class AccountValidation {

    public static final int MIN_USERNAME_LENGTH = 3;
    public static final int MAX_USERNAME_LENGTH = 50;
    public static final int MIN_PASSWORD_LENGTH = 8;
    public static final int MAX_PASSWORD_LENGTH = 72;

    private static final Pattern USERNAME_PATTERN = Pattern.compile(
            "^[A-Za-z0-9][A-Za-z0-9_.-]{1,48}[A-Za-z0-9]$");

    private AccountValidation() {
    }

    public static String normalizeUsername(String username) {
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Username is required.");
        }
        String normalized = username.trim();
        if (normalized.length() < MIN_USERNAME_LENGTH || normalized.length() > MAX_USERNAME_LENGTH) {
            throw new IllegalArgumentException("Username must be 3 to 50 characters.");
        }
        if (!USERNAME_PATTERN.matcher(normalized).matches()) {
            throw new IllegalArgumentException(
                    "Username may use letters, numbers, dot, underscore, and hyphen only.");
        }
        return normalized;
    }

    public static char[] normalizePassword(char[] password) {
        if (password == null) {
            throw new IllegalArgumentException("Password is required.");
        }
        char[] normalized = trim(password);
        try {
            if (normalized.length < MIN_PASSWORD_LENGTH || normalized.length > MAX_PASSWORD_LENGTH) {
                throw new IllegalArgumentException("Password must be 8 to 72 characters.");
            }
            boolean hasLetter = false;
            boolean hasDigit = false;
            for (char character : normalized) {
                if (Character.isLetter(character)) {
                    hasLetter = true;
                }
                if (Character.isDigit(character)) {
                    hasDigit = true;
                }
            }
            if (!hasLetter || !hasDigit) {
                throw new IllegalArgumentException("Password must contain at least one letter and one number.");
            }
            return normalized;
        } catch (RuntimeException exception) {
            Arrays.fill(normalized, '\0');
            throw exception;
        }
    }

    public static boolean passwordsMatch(char[] password, char[] confirmation) {
        return password != null && confirmation != null && Arrays.equals(password, confirmation);
    }

    public static void requirePasswordConfirmation(char[] password, char[] confirmation) {
        if (!passwordsMatch(password, confirmation)) {
            throw new IllegalArgumentException("Passwords do not match.");
        }
    }

    private static char[] trim(char[] value) {
        int start = 0;
        int end = value.length;
        while (start < end && Character.isWhitespace(value[start])) {
            start++;
        }
        while (end > start && Character.isWhitespace(value[end - 1])) {
            end--;
        }
        return Arrays.copyOfRange(value, start, end);
    }
}
