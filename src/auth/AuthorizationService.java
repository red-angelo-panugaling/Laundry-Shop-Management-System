package auth;

import java.awt.Component;
import javax.swing.JFrame;
import javax.swing.JOptionPane;

/** Central role checks used by screens before showing or performing operations. */
public final class AuthorizationService {

    private AuthorizationService() {
    }

    public static boolean isAllowed(UserSession session, Permission permission) {
        if (!SessionGuard.isValidSession(session) || permission == null) {
            return false;
        }

        if (session.getRole() == UserRole.ADMIN) {
            return true;
        }

        if (session.getRole() != UserRole.STAFF) {
            return false;
        }

        switch (permission) {
            case DASHBOARD_OPERATIONAL_METRICS:
            case CUSTOMER_VIEW:
            case CUSTOMER_CREATE:
            case CUSTOMER_UPDATE:
            case ORDER_VIEW:
            case ORDER_CREATE:
            case ORDER_UPDATE:
            case PROCESSING_OPERATE:
            case BILLING_VIEW:
            case BILLING_PAYMENT_UPDATE:
                return true;
            case DASHBOARD_FINANCIAL_METRICS:
            case CUSTOMER_DELETE:
            case ORDER_DELETE:
            case REPORTS_VIEW:
            case USER_MANAGEMENT:
            case ADMIN_SETTINGS:
            default:
                return false;
        }
    }

    /**
     * Enforces a permission at the operation boundary. Invalid sessions are
     * redirected through the shared login guard; valid but disallowed roles
     * receive a denial message and the operation must stop.
     */
    public static boolean requirePermission(UserSession session, Permission permission, Component parent) {
        if (!SessionGuard.isValidSession(session)) {
            JFrame protectedWindow = parent instanceof JFrame ? (JFrame) parent : null;
            SessionGuard.requireValidSession(session, protectedWindow);
            return false;
        }
        if (isAllowed(session, permission)) {
            return true;
        }

        JOptionPane.showMessageDialog(parent,
                "Your account does not have permission to perform this action.",
                "Permission Denied",
                JOptionPane.WARNING_MESSAGE);
        return false;
    }
}
