package laundry.shop.management.system;

import auth.AuthorizationService;
import auth.LoginForm;
import auth.Permission;
import auth.SessionGuard;
import auth.StaffAccountService;
import auth.UserSession;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.event.ActionEvent;
import java.sql.SQLException;
import java.util.Arrays;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.WindowConstants;
import javax.swing.border.EmptyBorder;

public class StaffAccountForm extends javax.swing.JFrame {

    private static final Color SUCCESS = new Color(43, 126, 91);
    private static final Color DANGER = new Color(173, 55, 62);

    private final UserSession session;
    private JTextField unTF;
    private JPasswordField cpw;
    private JPasswordField ccpw;
    private JButton createbtn;
    private JButton back;
    private JLabel feedbackLabel;

    public StaffAccountForm(UserSession session) {
        this.session = session;
        if (!SessionGuard.requireValidSession(session, this)) {
            dispose();
            return;
        }
        if (!AuthorizationService.requirePermission(session, Permission.USER_MANAGEMENT, this)) {
            dispose();
            return;
        }
        buildInterface();
    }

    private void buildInterface() {
        setTitle("Laundry Shop Management System | Staff Accounts");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1024, 620));
        setPreferredSize(new Dimension(1240, 720));

        SidebarPanel sidebar = new SidebarPanel(
                session,
                "Staff Accounts",
                this::dashboardActionPerformed,
                this::customersActionPerformed,
                this::ordersActionPerformed,
                this::processingActionPerformed,
                this::billingActionPerformed,
                this::reportsActionPerformed,
                this::staffAccountsActionPerformed,
                this::logoutActionPerformed);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(AppTheme.PAGE_BACKGROUND);
        root.add(sidebar, BorderLayout.WEST);
        root.add(createContent(), BorderLayout.CENTER);
        setContentPane(root);

        pack();
        setLocationRelativeTo(null);
    }

    private JPanel createContent() {
        JPanel content = new JPanel(new BorderLayout(0, 18));
        content.setBackground(AppTheme.PAGE_BACKGROUND);
        content.setBorder(new EmptyBorder(28, 34, 24, 34));

        JPanel heading = new JPanel(new BorderLayout(0, 5));
        heading.setOpaque(false);
        JLabel eyebrow = createLabel("USER MANAGEMENT", 11, Font.BOLD, AppTheme.BLUE);
        JLabel title = createLabel("Staff Accounts", 28, Font.BOLD, AppTheme.TEXT);
        JLabel subtitle = createLabel(
                "Create active STAFF accounts for your team. ADMIN access cannot be granted here.",
                13, Font.PLAIN, AppTheme.MUTED_TEXT);
        JPanel titleStack = new JPanel(new BorderLayout(0, 4));
        titleStack.setOpaque(false);
        titleStack.add(title, BorderLayout.NORTH);
        titleStack.add(subtitle, BorderLayout.CENTER);
        heading.add(eyebrow, BorderLayout.NORTH);
        heading.add(titleStack, BorderLayout.CENTER);

        JPanel cardWrap = new JPanel(new GridBagLayout());
        cardWrap.setOpaque(false);
        JPanel card = new JPanel();
        card.setBackground(AppTheme.SURFACE);
        card.setBorder(cardBorder(28, 36, 26, 36));
        card.setPreferredSize(new Dimension(560, 520));
        card.setMaximumSize(new Dimension(560, Integer.MAX_VALUE));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        unTF = new JTextField();
        styleField(unTF, 420);
        unTF.addActionListener(event -> createbtn.doClick());

        cpw = new JPasswordField();
        cpw.setEchoChar('*');
        styleField(cpw, 340);
        cpw.addActionListener(event -> createbtn.doClick());
        JButton showPasswordButton = createButton("Show", ButtonStyle.SECONDARY, 70, 42);
        showPasswordButton.addActionListener(
                event -> togglePasswordVisibility(cpw, showPasswordButton));

        ccpw = new JPasswordField();
        ccpw.setEchoChar('*');
        styleField(ccpw, 340);
        ccpw.addActionListener(event -> createbtn.doClick());
        JButton showConfirmButton = createButton("Show", ButtonStyle.SECONDARY, 70, 42);
        showConfirmButton.addActionListener(
                event -> togglePasswordVisibility(ccpw, showConfirmButton));

        feedbackLabel = createLabel("Only ADMIN accounts can create Staff accounts.",
                11, Font.PLAIN, AppTheme.MUTED_TEXT);
        feedbackLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        feedbackLabel.setBorder(new EmptyBorder(2, 1, 0, 1));
        feedbackLabel.setMinimumSize(new Dimension(420, 17));

        JLabel roleNote = createLabel("Role and status are assigned automatically: STAFF, active.",
                11, Font.PLAIN, AppTheme.MUTED_TEXT);
        roleNote.setAlignmentX(Component.LEFT_ALIGNMENT);

        createbtn = createButton("Create Staff Account", ButtonStyle.PRIMARY, 420, 44);
        createbtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        createbtn.addActionListener(this::createbtnActionPerformed);

        back = createButton("Back to Dashboard", ButtonStyle.SECONDARY, 420, 44);
        back.setAlignmentX(Component.LEFT_ALIGNMENT);
        back.addActionListener(this::backActionPerformed);

        card.add(createLabel("ACCOUNT DETAILS", 10, Font.BOLD, AppTheme.BLUE));
        card.add(Box.createVerticalStrut(8));
        card.add(createLabel("Create Staff Account", 24, Font.BOLD, AppTheme.TEXT));
        card.add(Box.createVerticalStrut(4));
        card.add(createLabel("The new account will be created with STAFF access only.",
                12, Font.PLAIN, AppTheme.MUTED_TEXT));
        card.add(Box.createVerticalStrut(20));
        card.add(createFieldPanel("Username", unTF));
        card.add(Box.createVerticalStrut(13));
        card.add(createFieldPanel("Password", createPasswordRow(cpw, showPasswordButton)));
        card.add(Box.createVerticalStrut(13));
        card.add(createFieldPanel("Confirm Password", createPasswordRow(ccpw, showConfirmButton)));
        card.add(Box.createVerticalStrut(9));
        card.add(feedbackLabel);
        card.add(Box.createVerticalStrut(4));
        card.add(roleNote);
        card.add(Box.createVerticalStrut(12));
        card.add(createbtn);
        card.add(Box.createVerticalStrut(9));
        card.add(back);

        cardWrap.add(card);
        content.add(heading, BorderLayout.NORTH);
        content.add(cardWrap, BorderLayout.CENTER);
        return content;
    }

    private JPanel createPasswordRow(JPasswordField field, JButton toggleButton) {
        JPanel row = new JPanel(new BorderLayout(8, 0));
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(420, 42));
        row.add(field, BorderLayout.CENTER);
        row.add(toggleButton, BorderLayout.EAST);
        return row;
    }

    private JPanel createFieldPanel(String labelText, Component field) {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel label = createLabel(labelText, 11, Font.BOLD, AppTheme.TEXT);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(label);
        panel.add(Box.createVerticalStrut(7));
        panel.add(field);
        return panel;
    }

    private JLabel createLabel(String text, int size, int style, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(AppTheme.font(size, style));
        label.setForeground(color);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    private void styleField(JTextField field, int width) {
        field.setFont(AppTheme.font(13, Font.PLAIN));
        field.setForeground(AppTheme.TEXT);
        field.setBackground(Color.WHITE);
        field.setCaretColor(AppTheme.BLUE);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppTheme.BORDER),
                new EmptyBorder(0, 12, 0, 12)));
        field.setPreferredSize(new Dimension(width, 42));
        field.setMinimumSize(new Dimension(Math.max(220, width - 80), 42));
        field.setMaximumSize(new Dimension(width, 42));
    }

    private javax.swing.border.Border cardBorder(int top, int left, int bottom, int right) {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppTheme.BORDER),
                new EmptyBorder(top, left, bottom, right));
    }

    private JButton createButton(String text, ButtonStyle style, int width, int height) {
        JButton button = new JButton(text);
        button.setFont(AppTheme.font(11, Font.BOLD));
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(width, height));
        button.setMinimumSize(new Dimension(Math.max(90, width - 20), height));
        Color border = style == ButtonStyle.PRIMARY ? AppTheme.BLUE : AppTheme.BORDER;
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(border), new EmptyBorder(0, 9, 0, 9)));
        if (style == ButtonStyle.PRIMARY) {
            button.setBackground(AppTheme.BLUE);
            button.setForeground(Color.WHITE);
        } else {
            button.setBackground(Color.WHITE);
            button.setForeground(AppTheme.BLUE_DARK);
        }
        return button;
    }

    private void togglePasswordVisibility(JPasswordField field, JButton toggleButton) {
        boolean showing = field.getEchoChar() == 0;
        field.setEchoChar(showing ? '*' : (char) 0);
        toggleButton.setText(showing ? "Show" : "Hide");
    }

    private void createbtnActionPerformed(ActionEvent evt) {
        if (!AuthorizationService.requirePermission(session, Permission.USER_MANAGEMENT, this)) {
            return;
        }

        String username = unTF.getText().trim();
        char[] password = cpw.getPassword();
        char[] confirmation = ccpw.getPassword();
        try {
            if (username.isEmpty()) {
                setFeedback("Username is required.", true);
                return;
            }
            if (username.length() > 50) {
                setFeedback("Username must be 50 characters or fewer.", true);
                return;
            }
            if (password.length == 0 || new String(password).trim().isEmpty()) {
                setFeedback("Password is required.", true);
                return;
            }
            if (!Arrays.equals(password, confirmation)) {
                setFeedback("Passwords do not match.", true);
                return;
            }

            createbtn.setEnabled(false);
            setFeedback("Creating staff account...", false);
            StaffAccountService.createStaffAccount(session, username, password);
            setFeedback("Staff account created successfully.", false);
            unTF.setText("");
            cpw.setText("");
            ccpw.setText("");
        } catch (StaffAccountService.DuplicateUsernameException exception) {
            setFeedback(exception.getMessage(), true);
        } catch (IllegalArgumentException exception) {
            setFeedback(exception.getMessage(), true);
        } catch (SecurityException exception) {
            setFeedback("You are not authorized to create staff accounts.", true);
        } catch (SQLException exception) {
            setFeedback("Unable to create staff account: " + exception.getMessage(), true);
        } catch (Exception exception) {
            setFeedback("Unable to create staff account: " + exception.getMessage(), true);
        } finally {
            Arrays.fill(password, '\0');
            Arrays.fill(confirmation, '\0');
            createbtn.setEnabled(true);
        }
    }

    private void setFeedback(String message, boolean error) {
        if (feedbackLabel == null) {
            return;
        }
        feedbackLabel.setText(message);
        feedbackLabel.setForeground(error ? DANGER : message.startsWith("Staff account created") ? SUCCESS : AppTheme.MUTED_TEXT);
    }

    private void dashboardActionPerformed(ActionEvent evt) {
        DashboardForm next = new DashboardForm(session);
        next.setVisible(true);
        dispose();
    }

    private void customersActionPerformed(ActionEvent evt) {
        CustomerForm next = new CustomerForm(session);
        next.setVisible(true);
        dispose();
    }

    private void ordersActionPerformed(ActionEvent evt) {
        OrderForm next = new OrderForm(session);
        next.setVisible(true);
        dispose();
    }

    private void processingActionPerformed(ActionEvent evt) {
        ProcessForm next = new ProcessForm(session);
        next.setVisible(true);
        dispose();
    }

    private void billingActionPerformed(ActionEvent evt) {
        BillingForm next = new BillingForm(session);
        next.setVisible(true);
        dispose();
    }

    private void reportsActionPerformed(ActionEvent evt) {
        if (!AuthorizationService.requirePermission(session, Permission.REPORTS_VIEW, this)) {
            return;
        }
        ReportsForm next = new ReportsForm(session);
        next.setVisible(true);
        dispose();
    }

    private void staffAccountsActionPerformed(ActionEvent evt) {
        createbtn.requestFocusInWindow();
    }

    private void backActionPerformed(ActionEvent evt) {
        dashboardActionPerformed(evt);
    }

    private void logoutActionPerformed(ActionEvent evt) {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to logout?", "Logout", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            if (session != null) {
                session.invalidate();
            }
            LoginForm next = new LoginForm();
            next.setVisible(true);
            dispose();
        }
    }

    private enum ButtonStyle { PRIMARY, SECONDARY }
}
