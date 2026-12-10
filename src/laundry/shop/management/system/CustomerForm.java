package laundry.shop.management.system;

import auth.AuthorizationService;
import auth.LoginForm;
import auth.Permission;
import auth.SessionGuard;
import auth.UserSession;
import database.DBconnection;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.regex.Pattern;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.JOptionPane;
import javax.swing.RowFilter;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.WindowConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

/** Customer management screen built in Java and styled with the shared theme. */
public class CustomerForm extends javax.swing.JFrame {

    private static final Color DANGER = new Color(173, 55, 62);
    private static final Color DANGER_LIGHT = new Color(253, 239, 240);
    private static final Color SUCCESS = new Color(43, 126, 91);

    private final UserSession session;
    private final DefaultTableModel tableModel;
    private final JTable customerTable;
    private final TableRowSorter<DefaultTableModel> sorter;
    private final JPanel tableCards;
    private final CardLayout tableCardLayout;

    private JTextField searchField;
    private JTextField nameField;
    private JTextField contactField;
    private JTextArea addressArea;
    private JLabel resultCountLabel;
    private JLabel emptyStateLabel;
    private JLabel feedbackLabel;
    private JButton updateButton;
    private JButton deleteButton;
    private int selectedCustomerId = -1;

    public CustomerForm() {
        this(null);
    }

    public CustomerForm(UserSession session) {
        this.session = session;
        if (!SessionGuard.requireValidSession(session, this)) {
            tableModel = null;
            customerTable = null;
            sorter = null;
            tableCards = null;
            tableCardLayout = null;
            return;
        }

        tableModel = new DefaultTableModel(
                new Object[]{"ID", "Customer name", "Contact", "Address"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int column) {
                return column == 0 ? Integer.class : String.class;
            }
        };
        customerTable = new JTable(tableModel);
        sorter = new TableRowSorter<DefaultTableModel>(tableModel);
        tableCardLayout = new CardLayout();
        tableCards = new JPanel(tableCardLayout);

        buildInterface();
        loadCustomers();
    }

    public UserSession getSession() {
        return session;
    }

    private void buildInterface() {
        setTitle("Laundry Shop Management System | Customers");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1024, 620));
        setPreferredSize(new Dimension(1240, 720));

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(AppTheme.PAGE_BACKGROUND);
        root.add(createSidebar(), BorderLayout.WEST);
        root.add(createPage(), BorderLayout.CENTER);
        setContentPane(root);

        pack();
        setLocationRelativeTo(null);
    }

    private SidebarPanel createSidebar() {
        return new SidebarPanel(
                session,
                "Customers",
                this::dashboardActionPerformed,
                this::customersActionPerformed,
                this::ordersActionPerformed,
                this::processingActionPerformed,
                this::billingActionPerformed,
                this::reportsActionPerformed,
                this::logoutActionPerformed);
    }

    private JPanel createPage() {
        JPanel page = new JPanel(new BorderLayout(0, 15));
        page.setBackground(AppTheme.PAGE_BACKGROUND);
        page.setBorder(new EmptyBorder(24, 26, 22, 26));
        page.add(createHeading(), BorderLayout.NORTH);
        page.add(createWorkspace(), BorderLayout.CENTER);
        return page;
    }

    private JPanel createHeading() {
        JPanel heading = new JPanel(new BorderLayout(0, 13));
        heading.setOpaque(false);

        JPanel titleStack = new JPanel();
        titleStack.setOpaque(false);
        titleStack.setLayout(new BoxLayout(titleStack, BoxLayout.Y_AXIS));

        JLabel eyebrow = new JLabel("CUSTOMER DIRECTORY");
        eyebrow.setFont(AppTheme.font(10, Font.BOLD));
        eyebrow.setForeground(AppTheme.BLUE);

        JLabel title = new JLabel("Customer management");
        title.setFont(AppTheme.font(26, Font.BOLD));
        title.setForeground(AppTheme.TEXT);

        JLabel subtitle = new JLabel("Add, find, and update customer profiles.");
        subtitle.setFont(AppTheme.font(13, Font.PLAIN));
        subtitle.setForeground(AppTheme.MUTED_TEXT);

        titleStack.add(eyebrow);
        titleStack.add(Box.createVerticalStrut(4));
        titleStack.add(title);
        titleStack.add(Box.createVerticalStrut(3));
        titleStack.add(subtitle);
        heading.add(titleStack, BorderLayout.NORTH);
        heading.add(createSearchToolbar(), BorderLayout.CENTER);
        return heading;
    }

    private JPanel createSearchToolbar() {
        JPanel toolbar = new JPanel(new BorderLayout(12, 0));
        toolbar.setOpaque(false);

        JLabel searchLabel = new JLabel("Search");
        searchLabel.setFont(AppTheme.font(12, Font.BOLD));
        searchLabel.setForeground(AppTheme.TEXT);

        searchField = new JTextField();
        styleTextField(searchField);
        searchField.setToolTipText("Search customer name, contact, or address");
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent event) {
                applySearchFilter();
            }

            @Override
            public void removeUpdate(DocumentEvent event) {
                applySearchFilter();
            }

            @Override
            public void changedUpdate(DocumentEvent event) {
                applySearchFilter();
            }
        });

        JPanel searchGroup = new JPanel(new BorderLayout(10, 0));
        searchGroup.setOpaque(false);
        searchGroup.add(searchLabel, BorderLayout.WEST);
        searchGroup.add(searchField, BorderLayout.CENTER);

        JButton newCustomerButton = createButton("New customer", ButtonStyle.SECONDARY);
        newCustomerButton.addActionListener(event -> {
            clearFields();
            setFeedback("Enter customer details, then choose Add Customer.", false);
            nameField.requestFocusInWindow();
        });

        toolbar.add(searchGroup, BorderLayout.CENTER);
        toolbar.add(newCustomerButton, BorderLayout.EAST);
        return toolbar;
    }

    private JSplitPane createWorkspace() {
        JSplitPane splitPane = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT,
                createTableCard(),
                createEditorCard());
        splitPane.setBorder(BorderFactory.createEmptyBorder());
        splitPane.setOpaque(false);
        splitPane.setDividerSize(12);
        splitPane.setResizeWeight(0.62);
        splitPane.setContinuousLayout(true);
        splitPane.setOneTouchExpandable(false);
        splitPane.setDividerLocation(0.62);
        return splitPane;
    }

    private JPanel createTableCard() {
        JPanel card = createCard();
        card.setLayout(new BorderLayout(0, 12));
        card.setBorder(cardBorder(17, 17, 14, 17));

        JPanel cardHeading = new JPanel(new BorderLayout());
        cardHeading.setOpaque(false);

        JLabel title = new JLabel("Customer list");
        title.setFont(AppTheme.font(15, Font.BOLD));
        title.setForeground(AppTheme.TEXT);

        resultCountLabel = new JLabel("Loading customers...");
        resultCountLabel.setFont(AppTheme.font(11, Font.PLAIN));
        resultCountLabel.setForeground(AppTheme.MUTED_TEXT);
        resultCountLabel.setHorizontalAlignment(SwingConstants.RIGHT);

        cardHeading.add(title, BorderLayout.WEST);
        cardHeading.add(resultCountLabel, BorderLayout.EAST);

        configureTable();
        JScrollPane tableScroll = new JScrollPane(customerTable);
        tableScroll.setBorder(BorderFactory.createLineBorder(AppTheme.BORDER));
        tableScroll.getViewport().setBackground(Color.WHITE);
        tableScroll.getVerticalScrollBar().setUnitIncrement(16);

        emptyStateLabel = new JLabel("", SwingConstants.CENTER);
        emptyStateLabel.setFont(AppTheme.font(13, Font.PLAIN));
        emptyStateLabel.setForeground(AppTheme.MUTED_TEXT);
        emptyStateLabel.setBorder(new EmptyBorder(24, 18, 24, 18));

        tableCards.setBackground(Color.WHITE);
        tableCards.add(tableScroll, "TABLE");
        tableCards.add(emptyStateLabel, "EMPTY");

        card.add(cardHeading, BorderLayout.NORTH);
        card.add(tableCards, BorderLayout.CENTER);
        return card;
    }

    private void configureTable() {
        customerTable.setRowSorter(sorter);
        customerTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        customerTable.setRowHeight(35);
        customerTable.setFont(AppTheme.font(12, Font.PLAIN));
        customerTable.setForeground(AppTheme.TEXT);
        customerTable.setBackground(Color.WHITE);
        customerTable.setSelectionBackground(AppTheme.BLUE_LIGHT);
        customerTable.setSelectionForeground(AppTheme.TEXT);
        customerTable.setGridColor(AppTheme.BORDER);
        customerTable.setShowVerticalLines(false);
        customerTable.setShowHorizontalLines(true);
        customerTable.setFillsViewportHeight(true);
        customerTable.setIntercellSpacing(new Dimension(0, 1));
        customerTable.setAutoCreateRowSorter(false);

        customerTable.getTableHeader().setFont(AppTheme.font(11, Font.BOLD));
        customerTable.getTableHeader().setForeground(AppTheme.MUTED_TEXT);
        customerTable.getTableHeader().setBackground(new Color(248, 250, 252));
        customerTable.getTableHeader().setPreferredSize(new Dimension(0, 38));
        customerTable.getTableHeader().setReorderingAllowed(false);

        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {
            @Override
            public java.awt.Component getTableCellRendererComponent(
                    JTable table, Object value, boolean selected, boolean focused, int row, int column) {
                java.awt.Component component = super.getTableCellRendererComponent(
                        table, value, selected, focused, row, column);
                if (!selected) {
                    component.setBackground(row % 2 == 0 ? Color.WHITE : new Color(250, 251, 253));
                    component.setForeground(AppTheme.TEXT);
                }
                setBorder(new EmptyBorder(0, column == 0 ? 12 : 8, 0, 8));
                return component;
            }
        };
        for (int column = 0; column < customerTable.getColumnModel().getColumnCount(); column++) {
            customerTable.getColumnModel().getColumn(column).setCellRenderer(renderer);
        }
        customerTable.getColumnModel().getColumn(0).setPreferredWidth(55);
        customerTable.getColumnModel().getColumn(0).setMaxWidth(75);
        customerTable.getColumnModel().getColumn(1).setPreferredWidth(175);
        customerTable.getColumnModel().getColumn(2).setPreferredWidth(120);
        customerTable.getColumnModel().getColumn(3).setPreferredWidth(190);

        customerTable.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent event) {
                if (event.getValueIsAdjusting()) {
                    return;
                }
                int viewRow = customerTable.getSelectedRow();
                if (viewRow >= 0) {
                    selectCustomer(customerTable.convertRowIndexToModel(viewRow));
                }
            }
        });
    }

    private JPanel createEditorCard() {
        JPanel card = createCard();
        card.setLayout(new BorderLayout(0, 14));
        card.setBorder(cardBorder(17, 17, 13, 17));

        JPanel heading = new JPanel();
        heading.setOpaque(false);
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Customer details");
        title.setFont(AppTheme.font(15, Font.BOLD));
        title.setForeground(AppTheme.TEXT);

        JLabel help = new JLabel("Select a row to edit, or enter a new customer.");
        help.setFont(AppTheme.font(11, Font.PLAIN));
        help.setForeground(AppTheme.MUTED_TEXT);

        heading.add(title);
        heading.add(Box.createVerticalStrut(5));
        heading.add(help);

        JPanel fields = new JPanel(new GridBagLayout());
        fields.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridwidth = 1;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.WEST;

        addFieldLabel(fields, c, 0, "Customer name");
        nameField = new JTextField();
        styleTextField(nameField);
        nameField.setToolTipText("Required; up to 100 characters");
        addField(fields, c, 1, nameField);

        addFieldLabel(fields, c, 2, "Contact");
        contactField = new JTextField();
        styleTextField(contactField);
        contactField.setToolTipText("Optional; up to 20 characters");
        addField(fields, c, 3, contactField);

        addFieldLabel(fields, c, 4, "Address");
        addressArea = new JTextArea(4, 20);
        addressArea.setFont(AppTheme.font(12, Font.PLAIN));
        addressArea.setForeground(AppTheme.TEXT);
        addressArea.setBackground(Color.WHITE);
        addressArea.setLineWrap(true);
        addressArea.setWrapStyleWord(true);
        addressArea.setBorder(new EmptyBorder(9, 10, 9, 10));
        JScrollPane addressScroll = new JScrollPane(addressArea);
        addressScroll.setPreferredSize(new Dimension(250, 92));
        addressScroll.setBorder(BorderFactory.createLineBorder(AppTheme.BORDER));
        addField(fields, c, 5, addressScroll);

        JPanel actionStack = new JPanel();
        actionStack.setOpaque(false);
        actionStack.setLayout(new BoxLayout(actionStack, BoxLayout.Y_AXIS));

        JPanel primaryActions = new JPanel(new GridLayout(1, 2, 8, 0));
        primaryActions.setOpaque(false);
        JButton addButton = createButton("Add Customer", ButtonStyle.PRIMARY);
        updateButton = createButton("Update Customer", ButtonStyle.SECONDARY);
        updateButton.setEnabled(false);
        deleteButton = createButton("Delete Customer", ButtonStyle.DANGER);
        deleteButton.setVisible(AuthorizationService.isAllowed(session, Permission.CUSTOMER_DELETE));
        setDeleteEnabled(false);
        addButton.addActionListener(event -> addActionPerformed(event));
        updateButton.addActionListener(event -> updateActionPerformed(event));
        primaryActions.add(addButton);
        primaryActions.add(updateButton);

        JPanel secondaryActions = new JPanel(new GridLayout(1, 2, 8, 0));
        secondaryActions.setOpaque(false);
        JButton clearButton = createButton("Clear form", ButtonStyle.SECONDARY);
        clearButton.addActionListener(event -> clearActionPerformed(event));
        deleteButton.addActionListener(event -> deletebtnActionPerformed(event));
        secondaryActions.add(clearButton);
        secondaryActions.add(deleteButton);

        feedbackLabel = new JLabel(" ");
        feedbackLabel.setFont(AppTheme.font(11, Font.PLAIN));
        feedbackLabel.setForeground(AppTheme.MUTED_TEXT);
        feedbackLabel.setBorder(new EmptyBorder(6, 1, 0, 1));

        actionStack.add(primaryActions);
        actionStack.add(Box.createVerticalStrut(7));
        actionStack.add(secondaryActions);
        actionStack.add(feedbackLabel);

        card.add(heading, BorderLayout.NORTH);
        card.add(fields, BorderLayout.CENTER);
        card.add(actionStack, BorderLayout.SOUTH);
        return card;
    }

    private void addFieldLabel(JPanel fields, GridBagConstraints base, int row, String text) {
        GridBagConstraints c = (GridBagConstraints) base.clone();
        c.gridy = row;
        c.insets = new Insets(row == 0 ? 0 : 7, 0, 4, 0);
        JLabel label = new JLabel(text);
        label.setFont(AppTheme.font(11, Font.BOLD));
        label.setForeground(AppTheme.TEXT);
        fields.add(label, c);
    }

    private void addField(JPanel fields, GridBagConstraints base, int row, java.awt.Component component) {
        GridBagConstraints c = (GridBagConstraints) base.clone();
        c.gridy = row;
        c.insets = new Insets(0, 0, 3, 0);
        fields.add(component, c);
    }

    private JPanel createCard() {
        JPanel card = new JPanel();
        card.setBackground(AppTheme.SURFACE);
        return card;
    }

    private javax.swing.border.Border cardBorder(int top, int left, int bottom, int right) {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppTheme.BORDER),
                new EmptyBorder(top, left, bottom, right));
    }

    private void styleTextField(JTextField field) {
        field.setFont(AppTheme.font(12, Font.PLAIN));
        field.setForeground(AppTheme.TEXT);
        field.setBackground(Color.WHITE);
        field.setCaretColor(AppTheme.BLUE);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppTheme.BORDER),
                new EmptyBorder(0, 10, 0, 10)));
        field.setPreferredSize(new Dimension(160, 38));
    }

    private enum ButtonStyle {
        PRIMARY, SECONDARY, DANGER
    }

    private JButton createButton(String text, ButtonStyle style) {
        JButton button = new JButton(text);
        button.setFont(AppTheme.font(11, Font.BOLD));
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(130, 38));
        button.setMinimumSize(new Dimension(110, 36));
        Color borderColor = style == ButtonStyle.PRIMARY
                ? AppTheme.BLUE : style == ButtonStyle.DANGER ? DANGER : AppTheme.BORDER;
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borderColor),
                new EmptyBorder(0, 8, 0, 8)));
        if (style == ButtonStyle.PRIMARY) {
            button.setBackground(AppTheme.BLUE);
            button.setForeground(Color.WHITE);
        } else if (style == ButtonStyle.DANGER) {
            button.setBackground(DANGER_LIGHT);
            button.setForeground(DANGER);
        } else {
            button.setBackground(Color.WHITE);
            button.setForeground(AppTheme.BLUE_DARK);
        }
        return button;
    }

    private void loadCustomers() {
        if (!AuthorizationService.requirePermission(session, Permission.CUSTOMER_VIEW, this)) {
            return;
        }

        try (Connection conn = DBconnection.getConnection()) {
            if (conn == null) {
                setFeedback("Could not connect to the database. Customer list was not loaded.", true);
                return;
            }

            tableModel.setRowCount(0);
            String sql = "SELECT * FROM customers ORDER BY id DESC";
            try (PreparedStatement statement = conn.prepareStatement(sql);
                 ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    tableModel.addRow(new Object[]{
                        result.getInt("id"),
                        result.getString("name"),
                        result.getString("contact"),
                        result.getString("address")
                    });
                }
            }
            updateTableState();
            setFeedback("Customer list is up to date.", false);
        } catch (SQLException exception) {
            setFeedback("Could not load customers: " + exception.getMessage(), true);
        }
    }

    private void applySearchFilter() {
        String query = searchField.getText().trim();
        if (query.isEmpty()) {
            sorter.setRowFilter(null);
        } else {
            sorter.setRowFilter(RowFilter.regexFilter(
                    "(?i)" + Pattern.quote(query), 1, 2, 3));
        }

        if (selectedCustomerId > 0) {
            int modelRow = findModelRow(selectedCustomerId);
            if (modelRow < 0 || customerTable.convertRowIndexToView(modelRow) < 0) {
                clearFields();
            }
        }
        updateTableState();
    }

    private int findModelRow(int customerId) {
        for (int row = 0; row < tableModel.getRowCount(); row++) {
            if (((Integer) tableModel.getValueAt(row, 0)).intValue() == customerId) {
                return row;
            }
        }
        return -1;
    }

    private void updateTableState() {
        int total = tableModel.getRowCount();
        int shown = customerTable.getRowCount();
        resultCountLabel.setText(shown == total
                ? total + (total == 1 ? " customer" : " customers")
                : "Showing " + shown + " of " + total);

        emptyStateLabel.setText(total == 0
                ? "No customers yet. Add a customer to get started."
                : "No customers match your search.");
        tableCardLayout.show(tableCards, shown == 0 ? "EMPTY" : "TABLE");
    }

    private void selectCustomer(int modelRow) {
        selectedCustomerId = ((Integer) tableModel.getValueAt(modelRow, 0)).intValue();
        nameField.setText(valueAt(modelRow, 1));
        contactField.setText(valueAt(modelRow, 2));
        addressArea.setText(valueAt(modelRow, 3));
        updateButton.setEnabled(true);
        setDeleteEnabled(true);
        setFeedback("Customer selected. Update the details or clear the form.", false);
    }

    private String valueAt(int row, int column) {
        Object value = tableModel.getValueAt(row, column);
        return value == null ? "" : value.toString();
    }

    private void addActionPerformed(ActionEvent event) {
        if (!AuthorizationService.requirePermission(session, Permission.CUSTOMER_CREATE, this)) {
            return;
        }
        CustomerValues values = readAndValidateFields();
        if (values == null) {
            return;
        }

        String sql = "INSERT INTO customers (name, contact, address) VALUES (?, ?, ?)";
        try (Connection conn = DBconnection.getConnection()) {
            if (conn == null) {
                setFeedback("Could not connect to the database. Customer was not added.", true);
                return;
            }
            try (PreparedStatement statement = conn.prepareStatement(sql)) {
                statement.setString(1, values.name);
                statement.setString(2, values.contact);
                statement.setString(3, values.address);
                statement.executeUpdate();
            }
            clearFields();
            loadCustomers();
            setFeedback("Customer added successfully.", false);
        } catch (Exception exception) {
            setFeedback("Could not add customer: " + exception.getMessage(), true);
        }
    }

    private void updateActionPerformed(ActionEvent event) {
        if (!AuthorizationService.requirePermission(session, Permission.CUSTOMER_UPDATE, this)) {
            return;
        }
        if (selectedCustomerId < 0) {
            setFeedback("Select a customer from the list before updating.", true);
            return;
        }
        CustomerValues values = readAndValidateFields();
        if (values == null) {
            return;
        }

        String sql = "UPDATE customers SET name = ?, contact = ?, address = ? WHERE id = ?";
        try (Connection conn = DBconnection.getConnection()) {
            if (conn == null) {
                setFeedback("Could not connect to the database. Customer was not updated.", true);
                return;
            }
            try (PreparedStatement statement = conn.prepareStatement(sql)) {
                statement.setString(1, values.name);
                statement.setString(2, values.contact);
                statement.setString(3, values.address);
                statement.setInt(4, selectedCustomerId);
                int changed = statement.executeUpdate();
                if (changed == 0) {
                    setFeedback("That customer is no longer available. Refresh the list and try again.", true);
                    return;
                }
            }
            clearFields();
            loadCustomers();
            setFeedback("Customer updated successfully.", false);
        } catch (Exception exception) {
            setFeedback("Could not update customer: " + exception.getMessage(), true);
        }
    }

    private void deletebtnActionPerformed(ActionEvent event) {
        if (!AuthorizationService.requirePermission(session, Permission.CUSTOMER_DELETE, this)) {
            return;
        }
        if (selectedCustomerId < 0) {
            setFeedback("Select a customer from the list before deleting.", true);
            return;
        }

        String customerName = nameField.getText().trim();
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Delete " + customerName + "? This action cannot be undone.",
                "Delete customer",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        String sql = "DELETE FROM customers WHERE id = ?";
        try (Connection conn = DBconnection.getConnection()) {
            if (conn == null) {
                setFeedback("Could not connect to the database. Customer was not deleted.", true);
                return;
            }
            try (PreparedStatement statement = conn.prepareStatement(sql)) {
                statement.setInt(1, selectedCustomerId);
                int changed = statement.executeUpdate();
                if (changed == 0) {
                    setFeedback("That customer is no longer available. Refresh the list and try again.", true);
                    return;
                }
            }
            clearFields();
            loadCustomers();
            setFeedback("Customer deleted successfully.", false);
        } catch (Exception exception) {
            setFeedback("Could not delete customer: " + exception.getMessage(), true);
        }
    }

    private CustomerValues readAndValidateFields() {
        String name = nameField.getText().trim();
        String contact = contactField.getText().trim();
        String address = addressArea.getText().trim();

        if (name.isEmpty()) {
            setFeedback("Customer name is required.", true);
            nameField.requestFocusInWindow();
            return null;
        }
        if (name.length() > 100) {
            setFeedback("Customer name must be 100 characters or fewer.", true);
            nameField.requestFocusInWindow();
            return null;
        }
        if (contact.length() > 20) {
            setFeedback("Contact must be 20 characters or fewer.", true);
            contactField.requestFocusInWindow();
            return null;
        }
        if (address.length() > 255) {
            setFeedback("Address must be 255 characters or fewer.", true);
            addressArea.requestFocusInWindow();
            return null;
        }
        return new CustomerValues(name, contact, address);
    }

    private void clearActionPerformed(ActionEvent event) {
        clearFields();
        setFeedback("Customer fields cleared.", false);
    }

    private void clearFields() {
        selectedCustomerId = -1;
        customerTable.clearSelection();
        nameField.setText("");
        contactField.setText("");
        addressArea.setText("");
        updateButton.setEnabled(false);
        setDeleteEnabled(false);
    }

    private void setDeleteEnabled(boolean enabled) {
        boolean permitted = AuthorizationService.isAllowed(session, Permission.CUSTOMER_DELETE);
        deleteButton.setEnabled(enabled && permitted);
        deleteButton.setForeground(enabled && permitted ? DANGER : AppTheme.MUTED_TEXT);
        deleteButton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(enabled && permitted ? DANGER : AppTheme.BORDER),
                new EmptyBorder(0, 8, 0, 8)));
    }

    private void setFeedback(String message, boolean error) {
        if (feedbackLabel == null) {
            return;
        }
        feedbackLabel.setText(message);
        feedbackLabel.setForeground(error ? DANGER : SUCCESS);
    }

    private void dashboardActionPerformed(ActionEvent event) {
        navigate(new DashboardForm(session));
    }

    private void customersActionPerformed(ActionEvent event) {
        loadCustomers();
    }

    private void ordersActionPerformed(ActionEvent event) {
        navigate(new OrderForm(session));
    }

    private void processingActionPerformed(ActionEvent event) {
        navigate(new ProcessForm(session));
    }

    private void billingActionPerformed(ActionEvent event) {
        navigate(new BillingForm(session));
    }

    private void reportsActionPerformed(ActionEvent event) {
        if (!AuthorizationService.requirePermission(session, Permission.REPORTS_VIEW, this)) {
            return;
        }
        navigate(new ReportsForm(session));
    }

    private void logoutActionPerformed(ActionEvent event) {
        int confirm = JOptionPane.showConfirmDialog(
                this, "Are you sure you want to log out?", "Log out", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            session.invalidate();
            navigate(new LoginForm());
        }
    }

    private void navigate(javax.swing.JFrame next) {
        next.setVisible(true);
        dispose();
    }

    private static final class CustomerValues {
        private final String name;
        private final String contact;
        private final String address;

        private CustomerValues(String name, String contact, String address) {
            this.name = name;
            this.contact = contact;
            this.address = address;
        }
    }

    public static void main(String args[]) {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException | InstantiationException | IllegalAccessException
                | javax.swing.UnsupportedLookAndFeelException exception) {
            java.util.logging.Logger.getLogger(CustomerForm.class.getName())
                    .log(java.util.logging.Level.SEVERE, null, exception);
        }

        java.awt.EventQueue.invokeLater(new Runnable() {
            @Override
            public void run() {
                SessionGuard.openLogin();
            }
        });
    }
}
