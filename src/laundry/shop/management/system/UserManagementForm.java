package laundry.shop.management.system;

import auth.AccountStatus;
import auth.AccountValidation;
import auth.AuthorizationService;
import auth.DuplicateUsernameException;
import auth.LoginForm;
import auth.Permission;
import auth.SessionGuard;
import auth.UserManagementService;
import auth.UserManagementService.UserAccount;
import auth.UserRole;
import auth.UserSession;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.WindowConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public class UserManagementForm extends javax.swing.JFrame {

    private static final Color DANGER = new Color(173, 55, 62);
    private static final Color SUCCESS = new Color(43, 126, 91);

    private final UserSession session;
    private final List<UserAccount> displayedAccounts = new ArrayList<UserAccount>();

    private JTextField searchTF;
    private JComboBox<String> statusFilter;
    private JLabel summaryLabel;
    private JLabel feedbackLabel;
    private JTable accountsTable;
    private DefaultTableModel tableModel;
    private JButton viewButton;
    private JButton editButton;
    private JButton approveButton;
    private JButton rejectButton;
    private JButton deactivateButton;
    private JButton reactivateButton;

    public UserManagementForm(UserSession session) {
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
        loadAccounts();
    }

    private void buildInterface() {
        setTitle("Laundry Shop Management System | User Management");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1024, 620));
        setPreferredSize(new Dimension(1240, 720));

        SidebarPanel sidebar = new SidebarPanel(
                session,
                "User Management",
                this::dashboardActionPerformed,
                this::customersActionPerformed,
                this::ordersActionPerformed,
                this::processingActionPerformed,
                this::billingActionPerformed,
                this::reportsActionPerformed,
                this::userManagementActionPerformed,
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
        JPanel content = new JPanel(new BorderLayout(0, 14));
        content.setBackground(AppTheme.PAGE_BACKGROUND);
        content.setBorder(new EmptyBorder(24, 30, 22, 30));
        content.add(createHeading(), BorderLayout.NORTH);
        content.add(createTableCard(), BorderLayout.CENTER);
        return content;
    }

    private JPanel createHeading() {
        JPanel heading = new JPanel(new BorderLayout(0, 5));
        heading.setOpaque(false);
        JLabel eyebrow = createLabel("USER MANAGEMENT", 10, Font.BOLD, AppTheme.BLUE);
        JLabel title = createLabel("User accounts", 26, Font.BOLD, AppTheme.TEXT);
        JLabel subtitle = createLabel(
                "Review registrations, manage STAFF accounts, and control login status. Administrator accounts are protected.",
                12, Font.PLAIN, AppTheme.MUTED_TEXT);
        JPanel titleStack = new JPanel(new BorderLayout(0, 4));
        titleStack.setOpaque(false);
        titleStack.add(title, BorderLayout.NORTH);
        titleStack.add(subtitle, BorderLayout.CENTER);
        heading.add(eyebrow, BorderLayout.NORTH);
        heading.add(titleStack, BorderLayout.CENTER);
        return heading;
    }

    private JPanel createTableCard() {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);

        JPanel card = new JPanel(new BorderLayout(0, 12));
        card.setBackground(AppTheme.SURFACE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppTheme.BORDER),
                new EmptyBorder(18, 20, 16, 20)));
        card.add(createToolbar(), BorderLayout.NORTH);
        card.add(createTableScroll(), BorderLayout.CENTER);
        card.add(createActions(), BorderLayout.SOUTH);
        wrapper.add(card, BorderLayout.CENTER);
        return wrapper;
    }

    private JPanel createToolbar() {
        JPanel toolbar = new JPanel(new BorderLayout(12, 0));
        toolbar.setOpaque(false);

        JPanel filters = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 8, 0));
        filters.setOpaque(false);
        searchTF = new JTextField(20);
        styleField(searchTF);
        searchTF.addActionListener(event -> loadAccounts());
        statusFilter = new JComboBox<String>(new String[]{
                "All Accounts", "Pending Requests", "Active Staff", "Rejected Requests", "Deactivated"
        });
        styleCombo(statusFilter);
        statusFilter.addActionListener(event -> loadAccounts());

        JButton refreshButton = createButton("Refresh", ButtonStyle.SECONDARY, 100, 38);
        refreshButton.addActionListener(this::refreshActionPerformed);

        filters.add(createLabel("Search", 10, Font.BOLD, AppTheme.MUTED_TEXT));
        filters.add(searchTF);
        filters.add(createLabel("Section", 10, Font.BOLD, AppTheme.MUTED_TEXT));
        filters.add(statusFilter);
        filters.add(refreshButton);

        summaryLabel = createLabel("Loading accounts...", 11, Font.PLAIN, AppTheme.MUTED_TEXT);
        toolbar.add(filters, BorderLayout.WEST);
        toolbar.add(summaryLabel, BorderLayout.EAST);
        return toolbar;
    }

    private JScrollPane createTableScroll() {
        String[] columns = {"ID", "Username", "Role", "Status", "Active", "Created", "Reviewed By", "Reviewed", "Note"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        accountsTable = new JTable(tableModel);
        accountsTable.setFont(AppTheme.font(12, Font.PLAIN));
        accountsTable.setRowHeight(30);
        accountsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        accountsTable.setFillsViewportHeight(true);
        accountsTable.setShowGrid(true);
        accountsTable.setGridColor(AppTheme.BORDER);
        accountsTable.setBackground(Color.WHITE);
        accountsTable.setSelectionBackground(new Color(232, 241, 250));
        accountsTable.setSelectionForeground(AppTheme.TEXT);
        accountsTable.getTableHeader().setFont(AppTheme.font(11, Font.BOLD));
        accountsTable.getTableHeader().setBackground(new Color(245, 248, 252));
        accountsTable.getTableHeader().setForeground(AppTheme.TEXT);
        accountsTable.getTableHeader().setReorderingAllowed(false);
        accountsTable.getSelectionModel().addListSelectionListener(event -> updateButtonsForSelection());
        JScrollPane scroll = new JScrollPane(accountsTable);
        scroll.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppTheme.BORDER),
                BorderFactory.createEmptyBorder(0, 0, 0, 0)));
        scroll.getViewport().setBackground(Color.WHITE);
        scroll.setPreferredSize(new Dimension(980, 420));
        return scroll;
    }

    private JPanel createActions() {
        JPanel actions = new JPanel(new BorderLayout(0, 8));
        actions.setOpaque(false);

        JPanel buttons = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 7, 0));
        buttons.setOpaque(false);
        JButton createButton = createButton("Create Staff Account", ButtonStyle.PRIMARY, 178, 38);
        createButton.addActionListener(this::createStaffActionPerformed);
        viewButton = createButton("View Details", ButtonStyle.SECONDARY, 118, 38);
        viewButton.addActionListener(this::viewDetailsActionPerformed);
        editButton = createButton("Edit Username", ButtonStyle.SECONDARY, 130, 38);
        editButton.addActionListener(this::editUsernameActionPerformed);
        approveButton = createButton("Approve", ButtonStyle.PRIMARY, 96, 38);
        approveButton.addActionListener(this::approveActionPerformed);
        rejectButton = createButton("Reject", ButtonStyle.SECONDARY, 88, 38);
        rejectButton.addActionListener(this::rejectActionPerformed);
        deactivateButton = createButton("Deactivate", ButtonStyle.SECONDARY, 112, 38);
        deactivateButton.addActionListener(this::deactivateActionPerformed);
        reactivateButton = createButton("Reactivate", ButtonStyle.SECONDARY, 112, 38);
        reactivateButton.addActionListener(this::reactivateActionPerformed);
        buttons.add(createButton);
        buttons.add(viewButton);
        buttons.add(editButton);
        buttons.add(approveButton);
        buttons.add(rejectButton);
        buttons.add(deactivateButton);
        buttons.add(reactivateButton);

        feedbackLabel = createLabel("Select an account to view or manage it.", 11, Font.PLAIN, AppTheme.MUTED_TEXT);
        feedbackLabel.setBorder(new EmptyBorder(2, 1, 0, 1));
        actions.add(buttons, BorderLayout.NORTH);
        actions.add(feedbackLabel, BorderLayout.SOUTH);
        updateButtonsForSelection();
        return actions;
    }

    private void loadAccounts() {
        if (!AuthorizationService.requirePermission(session, Permission.USER_MANAGEMENT, this)) {
            return;
        }
        int previousId = selectedAccountId();
        try {
            displayedAccounts.clear();
            displayedAccounts.addAll(UserManagementService.listAccounts(
                    session, searchTF.getText(), selectedStatus()));
            populateTable();
            summaryLabel.setText(summaryText());
            if (previousId > 0) {
                selectAccount(previousId);
            }
            updateButtonsForSelection();
            setFeedback(displayedAccounts.isEmpty()
                    ? "No accounts match the current filter."
                    : "Loaded " + displayedAccounts.size() + " account(s).", false);
        } catch (SQLException exception) {
            setFeedback("Unable to load accounts: " + exception.getMessage(), true);
        } catch (Exception exception) {
            setFeedback("Unable to load accounts: " + exception.getMessage(), true);
        }
    }

    private void populateTable() {
        tableModel.setRowCount(0);
        if (displayedAccounts.isEmpty()) {
            tableModel.addRow(new Object[]{"", "No matching accounts", "", "", "", "", "", "", ""});
            return;
        }
        for (UserAccount account : displayedAccounts) {
            tableModel.addRow(new Object[]{
                    account.getId(),
                    account.getUsername(),
                    account.getRole().name(),
                    account.getStatus().name(),
                    account.isActive() ? "Yes" : "No",
                    format(account.getCreatedAt()),
                    nullToDash(account.getReviewedBy()),
                    format(account.getReviewedAt()),
                    nullToDash(account.getReviewNote())
            });
        }
    }

    private String summaryText() {
        int pending = 0;
        int active = 0;
        int rejected = 0;
        int deactivated = 0;
        for (UserAccount account : displayedAccounts) {
            switch (account.getStatus()) {
                case PENDING:
                    pending++;
                    break;
                case ACTIVE:
                    active++;
                    break;
                case REJECTED:
                    rejected++;
                    break;
                case DEACTIVATED:
                    deactivated++;
                    break;
                default:
                    break;
            }
        }
        return "Pending " + pending + "  |  Active " + active
                + "  |  Rejected " + rejected + "  |  Deactivated " + deactivated;
    }

    private void updateButtonsForSelection() {
        UserAccount account = selectedAccount();
        boolean any = account != null && tableModel.getRowCount() > 0;
        boolean staff = any && account.getRole() == UserRole.STAFF;
        if (viewButton != null) {
            viewButton.setEnabled(any);
            editButton.setEnabled(staff);
            approveButton.setEnabled(staff && account.getStatus() == AccountStatus.PENDING);
            rejectButton.setEnabled(staff && account.getStatus() == AccountStatus.PENDING);
            deactivateButton.setEnabled(staff && account.getStatus() == AccountStatus.ACTIVE);
            reactivateButton.setEnabled(staff && account.getStatus() == AccountStatus.DEACTIVATED);
        }
    }

    private void createStaffActionPerformed(ActionEvent event) {
        if (!AuthorizationService.requirePermission(session, Permission.USER_MANAGEMENT, this)) {
            return;
        }
        Credentials credentials = showCreateDialog();
        if (credentials == null) {
            return;
        }
        try {
            int id = UserManagementService.createStaffAccount(
                    session, credentials.username, credentials.password);
            setFeedback("Staff account #" + id + " created and activated.", false);
            loadAccounts();
        } catch (DuplicateUsernameException exception) {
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
            Arrays.fill(credentials.password, '\0');
        }
    }

    private void viewDetailsActionPerformed(ActionEvent event) {
        if (!AuthorizationService.requirePermission(session, Permission.USER_MANAGEMENT, this)) {
            return;
        }
        UserAccount account = selectedAccount();
        if (account == null) {
            setFeedback("Select an account first.", true);
            return;
        }
        String details = "ID: " + account.getId()
                + "\nUsername: " + account.getUsername()
                + "\nRole: " + account.getRole().name()
                + "\nStatus: " + account.getStatus().name()
                + "\nLogin active: " + (account.isActive() ? "Yes" : "No")
                + "\nCreated: " + format(account.getCreatedAt())
                + "\nReviewed by: " + nullToDash(account.getReviewedBy())
                + "\nReviewed at: " + format(account.getReviewedAt())
                + "\nNote: " + nullToDash(account.getReviewNote());
        JOptionPane.showMessageDialog(this, details, "Account Details", JOptionPane.INFORMATION_MESSAGE);
        setFeedback("Details displayed. Passwords are never shown.", false);
    }

    private void editUsernameActionPerformed(ActionEvent event) {
        if (!AuthorizationService.requirePermission(session, Permission.USER_MANAGEMENT, this)) {
            return;
        }
        UserAccount account = selectedAccount();
        if (account == null) {
            setFeedback("Select a STAFF account first.", true);
            return;
        }
        String newValue = JOptionPane.showInputDialog(this,
                "New username for " + account.getUsername() + ":",
                "Edit Username", JOptionPane.QUESTION_MESSAGE);
        if (newValue == null) {
            return;
        }
        if (!confirm("Change username to " + newValue.trim() + "?", "Confirm Username Change")) {
            return;
        }
        try {
            boolean changed = UserManagementService.updateUsername(session, account.getId(), newValue);
            setFeedback(changed ? "Username updated." : "Account is no longer available.", !changed);
            loadAccounts();
        } catch (DuplicateUsernameException exception) {
            setFeedback(exception.getMessage(), true);
        } catch (IllegalArgumentException | IllegalStateException exception) {
            setFeedback(exception.getMessage(), true);
        } catch (SQLException exception) {
            setFeedback("Unable to update username: " + exception.getMessage(), true);
        }
    }

    private void approveActionPerformed(ActionEvent event) {
        if (!AuthorizationService.requirePermission(session, Permission.USER_MANAGEMENT, this)) {
            return;
        }
        UserAccount account = selectedAccount();
        if (account == null) {
            setFeedback("Select a pending request first.", true);
            return;
        }
        if (!confirm("Approve registration for " + account.getUsername() + " as STAFF?", "Approve Registration")) {
            return;
        }
        try {
            boolean changed = UserManagementService.approveRegistration(session, account.getId(), null);
            setFeedback(changed
                    ? "Registration approved. The account is now an active STAFF account."
                    : "This request is no longer pending.", !changed);
            loadAccounts();
        } catch (IllegalStateException exception) {
            setFeedback(exception.getMessage(), true);
        } catch (SQLException exception) {
            setFeedback("Unable to approve registration: " + exception.getMessage(), true);
        }
    }

    private void rejectActionPerformed(ActionEvent event) {
        if (!AuthorizationService.requirePermission(session, Permission.USER_MANAGEMENT, this)) {
            return;
        }
        UserAccount account = selectedAccount();
        if (account == null) {
            setFeedback("Select a pending request first.", true);
            return;
        }
        String note = JOptionPane.showInputDialog(this,
                "Optional reason for rejecting " + account.getUsername() + ":",
                "Reject Registration", JOptionPane.QUESTION_MESSAGE);
        if (note == null) {
            return;
        }
        if (!confirm("Reject registration for " + account.getUsername() + "?", "Reject Registration")) {
            return;
        }
        try {
            boolean changed = UserManagementService.rejectRegistration(session, account.getId(), note);
            setFeedback(changed
                    ? "Registration rejected. The account cannot sign in."
                    : "This request is no longer pending.", !changed);
            loadAccounts();
        } catch (IllegalStateException exception) {
            setFeedback(exception.getMessage(), true);
        } catch (SQLException exception) {
            setFeedback("Unable to reject registration: " + exception.getMessage(), true);
        }
    }

    private void deactivateActionPerformed(ActionEvent event) {
        if (!AuthorizationService.requirePermission(session, Permission.USER_MANAGEMENT, this)) {
            return;
        }
        UserAccount account = selectedAccount();
        if (account == null) {
            setFeedback("Select an active STAFF account first.", true);
            return;
        }
        if (!confirm("Deactivate " + account.getUsername() + "? The account will not be able to sign in.",
                "Deactivate Account")) {
            return;
        }
        try {
            boolean changed = UserManagementService.deactivateAccount(session, account.getId(), null);
            setFeedback(changed ? "Account deactivated." : "Account is no longer active.", !changed);
            loadAccounts();
        } catch (IllegalStateException exception) {
            setFeedback(exception.getMessage(), true);
        } catch (SQLException exception) {
            setFeedback("Unable to deactivate account: " + exception.getMessage(), true);
        }
    }

    private void reactivateActionPerformed(ActionEvent event) {
        if (!AuthorizationService.requirePermission(session, Permission.USER_MANAGEMENT, this)) {
            return;
        }
        UserAccount account = selectedAccount();
        if (account == null) {
            setFeedback("Select a deactivated STAFF account first.", true);
            return;
        }
        if (!confirm("Reactivate " + account.getUsername() + "? The account will be able to sign in again.",
                "Reactivate Account")) {
            return;
        }
        try {
            boolean changed = UserManagementService.reactivateAccount(session, account.getId(), null);
            setFeedback(changed ? "Account reactivated." : "Account is no longer deactivated.", !changed);
            loadAccounts();
        } catch (IllegalStateException exception) {
            setFeedback(exception.getMessage(), true);
        } catch (SQLException exception) {
            setFeedback("Unable to reactivate account: " + exception.getMessage(), true);
        }
    }

    private void refreshActionPerformed(ActionEvent event) {
        loadAccounts();
    }

    private Credentials showCreateDialog() {
        JTextField username = new JTextField(18);
        JPasswordField password = new JPasswordField(18);
        JPasswordField confirmation = new JPasswordField(18);
        JPanel panel = new JPanel(new GridLayout(3, 2, 8, 8));
        panel.add(createLabel("Username", 11, Font.BOLD, AppTheme.TEXT));
        panel.add(username);
        panel.add(createLabel("Password", 11, Font.BOLD, AppTheme.TEXT));
        panel.add(password);
        panel.add(createLabel("Confirm", 11, Font.BOLD, AppTheme.TEXT));
        panel.add(confirmation);

        int result = JOptionPane.showConfirmDialog(this, panel, "Create Staff Account",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        char[] supplied = password.getPassword();
        char[] suppliedConfirmation = confirmation.getPassword();
        try {
            if (result != JOptionPane.OK_OPTION) {
                return null;
            }
            AccountValidation.requirePasswordConfirmation(supplied, suppliedConfirmation);
            return new Credentials(username.getText(), Arrays.copyOf(supplied, supplied.length));
        } catch (IllegalArgumentException exception) {
            setFeedback(exception.getMessage(), true);
            return null;
        } finally {
            Arrays.fill(supplied, '\0');
            Arrays.fill(suppliedConfirmation, '\0');
        }
    }

    private boolean confirm(String message, String title) {
        return JOptionPane.showConfirmDialog(this, message, title,
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }

    private AccountStatus selectedStatus() {
        int index = statusFilter.getSelectedIndex();
        switch (index) {
            case 1:
                return AccountStatus.PENDING;
            case 2:
                return AccountStatus.ACTIVE;
            case 3:
                return AccountStatus.REJECTED;
            case 4:
                return AccountStatus.DEACTIVATED;
            default:
                return null;
        }
    }

    private UserAccount selectedAccount() {
        int row = accountsTable.getSelectedRow();
        if (row < 0 || row >= displayedAccounts.size()) {
            return null;
        }
        return displayedAccounts.get(row);
    }

    private int selectedAccountId() {
        UserAccount account = selectedAccount();
        return account == null ? 0 : account.getId();
    }

    private void selectAccount(int id) {
        for (int row = 0; row < displayedAccounts.size(); row++) {
            if (displayedAccounts.get(row).getId() == id) {
                accountsTable.setRowSelectionInterval(row, row);
                return;
            }
        }
    }

    private void setFeedback(String message, boolean error) {
        if (feedbackLabel == null) {
            return;
        }
        feedbackLabel.setText(message);
        feedbackLabel.setForeground(error ? DANGER
                : message.contains("created") || message.contains("approved") || message.contains("updated")
                        || message.contains("deactivated") || message.contains("reactivated")
                        || message.contains("rejected") ? SUCCESS : AppTheme.MUTED_TEXT);
    }

    private JLabel createLabel(String text, int size, int style, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(AppTheme.font(size, style));
        label.setForeground(color);
        return label;
    }

    private void styleField(JTextField field) {
        field.setFont(AppTheme.font(12, Font.PLAIN));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppTheme.BORDER), new EmptyBorder(0, 10, 0, 10)));
    }

    private void styleCombo(JComboBox<String> combo) {
        combo.setFont(AppTheme.font(12, Font.PLAIN));
        combo.setBackground(Color.WHITE);
        combo.setBorder(BorderFactory.createLineBorder(AppTheme.BORDER));
    }

    private JButton createButton(String text, ButtonStyle style, int width, int height) {
        JButton button = new JButton(text);
        button.setFont(AppTheme.font(10, Font.BOLD));
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(width, height));
        Color border = style == ButtonStyle.PRIMARY ? AppTheme.BLUE : AppTheme.BORDER;
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(border), new EmptyBorder(0, 7, 0, 7)));
        if (style == ButtonStyle.PRIMARY) {
            button.setBackground(AppTheme.BLUE);
            button.setForeground(Color.WHITE);
        } else {
            button.setBackground(Color.WHITE);
            button.setForeground(AppTheme.BLUE_DARK);
        }
        return button;
    }

    private String format(java.sql.Timestamp value) {
        return value == null ? "—" : value.toString();
    }

    private String nullToDash(String value) {
        return value == null || value.trim().isEmpty() ? "—" : value;
    }

    private void dashboardActionPerformed(ActionEvent event) {
        DashboardForm next = new DashboardForm(session);
        next.setVisible(true);
        dispose();
    }

    private void customersActionPerformed(ActionEvent event) {
        CustomerForm next = new CustomerForm(session);
        next.setVisible(true);
        dispose();
    }

    private void ordersActionPerformed(ActionEvent event) {
        OrderForm next = new OrderForm(session);
        next.setVisible(true);
        dispose();
    }

    private void processingActionPerformed(ActionEvent event) {
        ProcessForm next = new ProcessForm(session);
        next.setVisible(true);
        dispose();
    }

    private void billingActionPerformed(ActionEvent event) {
        BillingForm next = new BillingForm(session);
        next.setVisible(true);
        dispose();
    }

    private void reportsActionPerformed(ActionEvent event) {
        if (!AuthorizationService.requirePermission(session, Permission.REPORTS_VIEW, this)) {
            return;
        }
        ReportsForm next = new ReportsForm(session);
        next.setVisible(true);
        dispose();
    }

    private void userManagementActionPerformed(ActionEvent event) {
        loadAccounts();
    }

    private void logoutActionPerformed(ActionEvent event) {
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

    private static final class Credentials {
        private final String username;
        private final char[] password;

        private Credentials(String username, char[] password) {
            this.username = username;
            this.password = password;
        }
    }
}
