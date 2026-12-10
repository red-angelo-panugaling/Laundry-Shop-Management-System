package auth;

import java.awt.EventQueue;
import javax.swing.JFrame;
import javax.swing.JOptionPane;

/** Shared entry check for operational windows that require an active session. */
public final class SessionGuard {

    private SessionGuard() {
    }

    public static boolean isValidSession(UserSession session) {
        return session != null && session.isActive() && session.isValid()
                && AuthenticationService.isCurrentlyAuthorized(session);
    }

    public static boolean requireValidSession(UserSession session, JFrame protectedWindow) {
        if (isValidSession(session)) {
            return true;
        }

        if (protectedWindow != null) {
            protectedWindow.dispose();
        }
        JOptionPane.showMessageDialog(null,
                "An active sign-in is required. Please sign in to continue.",
                "Authentication Required",
                JOptionPane.WARNING_MESSAGE);
        openLogin();
        return false;
    }

    public static void openLogin() {
        Runnable showLogin = new Runnable() {
            public void run() {
                new LoginForm().setVisible(true);
            }
        };
        if (EventQueue.isDispatchThread()) {
            showLogin.run();
        } else {
            EventQueue.invokeLater(showLogin);
        }
    }
}
