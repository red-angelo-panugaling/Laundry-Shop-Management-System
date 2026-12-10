package laundry.shop.management.system;

import auth.AuthorizationService;
import auth.Permission;
import auth.UserSession;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

/** Fixed-width navigation shared by the six operational screens. */
public class SidebarPanel extends JPanel {

    private static final int SIDEBAR_WIDTH = 226;
    private static final Color ACTIVE_BACKGROUND = new Color(43, 91, 148);
    private static final Color NORMAL_TEXT = new Color(218, 228, 240);

    public SidebarPanel(UserSession session,
            String activeScreen,
            ActionListener dashboardAction,
            ActionListener customersAction,
            ActionListener ordersAction,
            ActionListener processingAction,
            ActionListener billingAction,
            ActionListener reportsAction,
            ActionListener logoutAction) {
        this(session, activeScreen, dashboardAction, customersAction, ordersAction,
                processingAction, billingAction, reportsAction, null, logoutAction);
    }

    public SidebarPanel(UserSession session,
            String activeScreen,
            ActionListener dashboardAction,
            ActionListener customersAction,
            ActionListener ordersAction,
            ActionListener processingAction,
            ActionListener billingAction,
            ActionListener reportsAction,
            ActionListener userManagementAction,
            ActionListener logoutAction) {
        super(new BorderLayout());
        setOpaque(true);
        setBackground(AppTheme.NAVY);
        setPreferredSize(new Dimension(SIDEBAR_WIDTH, 0));
        setMinimumSize(new Dimension(SIDEBAR_WIDTH, 0));
        setMaximumSize(new Dimension(SIDEBAR_WIDTH, Integer.MAX_VALUE));

        add(createBrand(), BorderLayout.NORTH);

        JPanel navigation = new JPanel();
        navigation.setOpaque(false);
        navigation.setLayout(new BoxLayout(navigation, BoxLayout.Y_AXIS));
        navigation.setBorder(new EmptyBorder(16, 14, 12, 14));
        navigation.add(createNavigationButton("Dashboard", activeScreen, dashboardAction));
        navigation.add(Box.createVerticalStrut(7));
        navigation.add(createNavigationButton("Customers", activeScreen, customersAction));
        navigation.add(Box.createVerticalStrut(7));
        navigation.add(createNavigationButton("Orders", activeScreen, ordersAction));
        navigation.add(Box.createVerticalStrut(7));
        navigation.add(createNavigationButton("Processing", activeScreen, processingAction));
        navigation.add(Box.createVerticalStrut(7));
        navigation.add(createNavigationButton("Billing", activeScreen, billingAction));
        navigation.add(Box.createVerticalStrut(7));
        if (AuthorizationService.isAllowed(session, Permission.REPORTS_VIEW)) {
            navigation.add(createNavigationButton("Reports", activeScreen, reportsAction));
        }
        if (userManagementAction != null && AuthorizationService.isAllowed(session, Permission.USER_MANAGEMENT)) {
            navigation.add(Box.createVerticalStrut(7));
            navigation.add(createNavigationButton("User Management", activeScreen, userManagementAction));
        }
        add(navigation, BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout(0, 10));
        footer.setOpaque(false);
        footer.setBorder(new EmptyBorder(12, 14, 20, 14));
        JButton logout = createNavigationButton("Log out", null, logoutAction);
        footer.add(logout, BorderLayout.NORTH);

        JLabel footerLabel = new JLabel("LAUNDRY OPERATIONS");
        footerLabel.setFont(AppTheme.font(9, Font.BOLD));
        footerLabel.setForeground(new Color(150, 171, 195));
        footerLabel.setHorizontalAlignment(SwingConstants.CENTER);
        footer.add(footerLabel, BorderLayout.SOUTH);
        add(footer, BorderLayout.SOUTH);
    }

    private JPanel createBrand() {
        JPanel brand = new JPanel(new BorderLayout(0, 5));
        brand.setOpaque(false);
        brand.setBorder(new EmptyBorder(28, 22, 20, 18));

        JLabel name = new JLabel("LAUNDRY");
        name.setFont(AppTheme.font(18, Font.BOLD));
        name.setForeground(Color.WHITE);

        JLabel caption = new JLabel("SHOP MANAGEMENT");
        caption.setFont(AppTheme.font(9, Font.BOLD));
        caption.setForeground(new Color(174, 194, 216));

        brand.add(name, BorderLayout.NORTH);
        brand.add(caption, BorderLayout.CENTER);
        return brand;
    }

    private JButton createNavigationButton(String text, String activeScreen, ActionListener action) {
        JButton button = new JButton(text);
        boolean selected = text.equals(activeScreen);
        button.setFont(AppTheme.font(13, selected ? Font.BOLD : Font.PLAIN));
        button.setForeground(selected ? Color.WHITE : NORMAL_TEXT);
        button.setBackground(selected ? ACTIVE_BACKGROUND : AppTheme.NAVY);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createEmptyBorder(0, 16, 0, 10));
        button.setPreferredSize(new Dimension(SIDEBAR_WIDTH - 28, 43));
        button.setMinimumSize(new Dimension(SIDEBAR_WIDTH - 28, 43));
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 43));
        button.setAlignmentX(LEFT_ALIGNMENT);
        button.setToolTipText(text);
        if (action != null) {
            button.addActionListener(action);
        }
        return button;
    }
}
