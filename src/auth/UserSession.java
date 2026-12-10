package auth;

/** Immutable identity and account state for one authenticated user session. */
public final class UserSession {

    private final int userId;
    private final String username;
    private final UserRole role;
    private final boolean active;
    private volatile boolean valid = true;

    public UserSession(int userId, String username, UserRole role, boolean active) {
        if (userId <= 0) {
            throw new IllegalArgumentException("A session requires a valid user ID.");
        }
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("A session requires a username.");
        }
        if (role == null) {
            throw new IllegalArgumentException("A session requires a role.");
        }
        this.userId = userId;
        this.username = username;
        this.role = role;
        this.active = active;
    }

    public int getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }

    public UserRole getRole() {
        return role;
    }

    public boolean isActive() {
        return active;
    }

    public boolean isValid() {
        return active && valid;
    }

    public void invalidate() {
        valid = false;
    }
}
