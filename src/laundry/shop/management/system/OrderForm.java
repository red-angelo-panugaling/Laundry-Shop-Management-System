package laundry.shop.management.system;

import auth.AuthorizationService;
import auth.LoginForm;
import auth.Permission;
import auth.SessionGuard;
import auth.UserSession;
import database.DBconnection;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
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
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.RowFilter;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.WindowConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.event.ListSelectionEvent;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

/** Orders management screen built in Java for the NetBeans Ant project. */
public class OrderForm extends javax.swing.JFrame {

    private static final Color DANGER = new Color(173, 55, 62);
    private static final Color DANGER_LIGHT = new Color(253, 239, 240);
    private static final Color SUCCESS = new Color(43, 126, 91);
    private static final Color WARNING = new Color(166, 111, 31);

    private final UserSession session;
    private DefaultTableModel tableModel;
    private JTable ordersTable;
    private TableRowSorter<DefaultTableModel> sorter;
    private JPanel tableCards;
    private java.awt.CardLayout tableCardLayout;
    private JTextField searchField;
    private JComboBox<CustomerOption> customerCombo;
    private JTextField weightField;
    private JComboBox<String> serviceCombo;
    private JCheckBox fabconCheck;
    private JCheckBox bleachCheck;
    private JCheckBox extraRinseCheck;
    private JLabel totalPreview;
    private JLabel resultCountLabel;
    private JLabel emptyStateLabel;
    private JLabel feedbackLabel;
    private JButton updateButton;
    private JButton deleteButton;
    private JButton addButton;
    private int selectedOrderId = -1;
    private int selectedOrderCustomerId = -1;

    public OrderForm() {
        this(null);
    }

    public OrderForm(UserSession session) {
        this.session = session;
        if (!SessionGuard.requireValidSession(session, this)) {
            return;
        }

        tableModel = new DefaultTableModel(new Object[]{
            "Order ID", "Customer ID", "Customer", "Service",
            "Weight (kg)", "Total", "Status", "Payment", "Add-ons"
        }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int column) {
                if (column == 0 || column == 1) return Integer.class;
                if (column == 4 || column == 5) return Double.class;
                return String.class;
            }
        };
        ordersTable = new JTable(tableModel);
        sorter = new TableRowSorter<DefaultTableModel>(tableModel);
        tableCardLayout = new java.awt.CardLayout();
        tableCards = new JPanel(tableCardLayout);

        buildInterface();
        loadCustomers();
        loadOrders();
    }

    public UserSession getSession() {
        return session;
    }

    private void buildInterface() {
        setTitle("Laundry Shop Management System | Orders");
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
                session, "Orders",
                this::dashboardActionPerformed,
                this::customersActionPerformed,
                this::ordersActionPerformed,
                this::processingActionPerformed,
                this::billingActionPerformed,
                this::reportsActionPerformed,
                this::logoutActionPerformed);
    }

    private JPanel createPage() {
        JPanel page = new JPanel(new BorderLayout(0, 14));
        page.setBackground(AppTheme.PAGE_BACKGROUND);
        page.setBorder(new EmptyBorder(20, 25, 20, 25));
        page.add(createHeading(), BorderLayout.NORTH);
        page.add(createWorkspace(), BorderLayout.CENTER);
        return page;
    }

    private JPanel createHeading() {
        JPanel heading = new JPanel(new BorderLayout(0, 11));
        heading.setOpaque(false);
        JPanel titleStack = new JPanel();
        titleStack.setOpaque(false);
        titleStack.setLayout(new BoxLayout(titleStack, BoxLayout.Y_AXIS));

        JButton back = new JButton("←  Dashboard");
        back.setFont(AppTheme.font(11, Font.BOLD));
        back.setForeground(AppTheme.BLUE_DARK);
        back.setBorder(BorderFactory.createEmptyBorder(0, 0, 4, 0));
        back.setContentAreaFilled(false);
        back.setFocusPainted(false);
        back.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        back.setAlignmentX(Component.LEFT_ALIGNMENT);
        back.addActionListener(this::backActionPerformed);

        JLabel eyebrow = new JLabel("ORDER WORKSPACE");
        eyebrow.setFont(AppTheme.font(10, Font.BOLD));
        eyebrow.setForeground(AppTheme.BLUE);
        JLabel title = new JLabel("Orders Management");
        title.setFont(AppTheme.font(26, Font.BOLD));
        title.setForeground(AppTheme.TEXT);
        JLabel subtitle = new JLabel("Create, find, and update laundry orders.");
        subtitle.setFont(AppTheme.font(13, Font.PLAIN));
        subtitle.setForeground(AppTheme.MUTED_TEXT);

        titleStack.add(back);
        titleStack.add(eyebrow);
        titleStack.add(Box.createVerticalStrut(3));
        titleStack.add(title);
        titleStack.add(Box.createVerticalStrut(2));
        titleStack.add(subtitle);
        heading.add(titleStack, BorderLayout.NORTH);
        heading.add(createSearchToolbar(), BorderLayout.CENTER);
        return heading;
    }

    private JPanel createSearchToolbar() {
        JPanel toolbar = new JPanel(new BorderLayout(12, 0));
        toolbar.setOpaque(false);
        JLabel label = new JLabel("Search orders");
        label.setFont(AppTheme.font(12, Font.BOLD));
        label.setForeground(AppTheme.TEXT);
        searchField = new JTextField();
        styleTextField(searchField);
        searchField.setToolTipText("Search by order ID, customer, service, status, or payment");
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { applySearchFilter(); }
            public void removeUpdate(DocumentEvent e) { applySearchFilter(); }
            public void changedUpdate(DocumentEvent e) { applySearchFilter(); }
        });

        JPanel group = new JPanel(new BorderLayout(10, 0));
        group.setOpaque(false);
        group.add(label, BorderLayout.WEST);
        group.add(searchField, BorderLayout.CENTER);
        JButton newOrder = createButton("New order", ButtonStyle.SECONDARY);
        newOrder.addActionListener(event -> {
            clearFields();
            setFeedback("Select a customer and enter the order details.", false);
            customerCombo.requestFocusInWindow();
        });
        toolbar.add(group, BorderLayout.CENTER);
        toolbar.add(newOrder, BorderLayout.EAST);
        return toolbar;
    }

    private JSplitPane createWorkspace() {
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, createTableCard(), createEditorCard());
        split.setBorder(BorderFactory.createEmptyBorder());
        split.setOpaque(false);
        split.setDividerSize(11);
        split.setResizeWeight(0.62);
        split.setContinuousLayout(true);
        split.setOneTouchExpandable(false);
        split.setDividerLocation(0.62);
        return split;
    }

    private JPanel createTableCard() {
        JPanel card = createCard();
        card.setLayout(new BorderLayout(0, 10));
        card.setBorder(cardBorder(14, 14, 12, 14));
        JPanel heading = new JPanel(new BorderLayout());
        heading.setOpaque(false);
        JLabel title = new JLabel("Order list");
        title.setFont(AppTheme.font(15, Font.BOLD));
        title.setForeground(AppTheme.TEXT);
        resultCountLabel = new JLabel("Loading orders...");
        resultCountLabel.setFont(AppTheme.font(11, Font.PLAIN));
        resultCountLabel.setForeground(AppTheme.MUTED_TEXT);
        resultCountLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        heading.add(title, BorderLayout.WEST);
        heading.add(resultCountLabel, BorderLayout.EAST);

        configureTable();
        JScrollPane scroll = new JScrollPane(ordersTable);
        scroll.setBorder(BorderFactory.createLineBorder(AppTheme.BORDER));
        scroll.getViewport().setBackground(Color.WHITE);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        emptyStateLabel = new JLabel("", SwingConstants.CENTER);
        emptyStateLabel.setFont(AppTheme.font(13, Font.PLAIN));
        emptyStateLabel.setForeground(AppTheme.MUTED_TEXT);
        emptyStateLabel.setBorder(new EmptyBorder(20, 14, 20, 14));
        tableCards.setBackground(Color.WHITE);
        tableCards.add(scroll, "TABLE");
        tableCards.add(emptyStateLabel, "EMPTY");
        card.add(heading, BorderLayout.NORTH);
        card.add(tableCards, BorderLayout.CENTER);
        return card;
    }

    private void configureTable() {
        ordersTable.setRowSorter(sorter);
        ordersTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        ordersTable.setRowHeight(34);
        ordersTable.setFont(AppTheme.font(11, Font.PLAIN));
        ordersTable.setForeground(AppTheme.TEXT);
        ordersTable.setBackground(Color.WHITE);
        ordersTable.setSelectionBackground(AppTheme.BLUE_LIGHT);
        ordersTable.setSelectionForeground(AppTheme.TEXT);
        ordersTable.setGridColor(AppTheme.BORDER);
        ordersTable.setShowVerticalLines(false);
        ordersTable.setShowHorizontalLines(true);
        ordersTable.setFillsViewportHeight(true);
        ordersTable.setIntercellSpacing(new Dimension(0, 1));
        ordersTable.setAutoCreateRowSorter(false);
        ordersTable.getTableHeader().setFont(AppTheme.font(10, Font.BOLD));
        ordersTable.getTableHeader().setForeground(AppTheme.MUTED_TEXT);
        ordersTable.getTableHeader().setBackground(new Color(248, 250, 252));
        ordersTable.getTableHeader().setPreferredSize(new Dimension(0, 36));
        ordersTable.getTableHeader().setReorderingAllowed(false);

        DefaultTableCellRenderer normal = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean selected, boolean focus, int row, int column) {
                Component component = super.getTableCellRendererComponent(table, value, selected, focus, row, column);
                if (!selected) {
                    component.setBackground(row % 2 == 0 ? Color.WHITE : new Color(250, 251, 253));
                    component.setForeground(AppTheme.TEXT);
                }
                setBorder(new EmptyBorder(0, column == 0 ? 9 : 7, 0, 6));
                setHorizontalAlignment(column == 4 || column == 5 ? SwingConstants.RIGHT : SwingConstants.LEFT);
                if (column == 5 && value instanceof Number) {
                    setText("Php " + String.format(java.util.Locale.US, "%,.2f", ((Number) value).doubleValue()));
                }
                if (column == 4 && value instanceof Number) {
                    setText(String.format(java.util.Locale.US, "%.2f", ((Number) value).doubleValue()));
                }
                return component;
            }
        };
        for (int column = 0; column < ordersTable.getColumnModel().getColumnCount(); column++) {
            ordersTable.getColumnModel().getColumn(column).setCellRenderer(normal);
        }
        ordersTable.getColumnModel().getColumn(1).setMinWidth(0);
        ordersTable.getColumnModel().getColumn(1).setMaxWidth(0);
        ordersTable.getColumnModel().getColumn(1).setPreferredWidth(0);
        ordersTable.getColumnModel().getColumn(8).setMinWidth(0);
        ordersTable.getColumnModel().getColumn(8).setMaxWidth(0);
        ordersTable.getColumnModel().getColumn(8).setPreferredWidth(0);
        ordersTable.getColumnModel().getColumn(0).setPreferredWidth(58);
        ordersTable.getColumnModel().getColumn(2).setPreferredWidth(126);
        ordersTable.getColumnModel().getColumn(3).setPreferredWidth(108);
        ordersTable.getColumnModel().getColumn(4).setPreferredWidth(65);
        ordersTable.getColumnModel().getColumn(5).setPreferredWidth(80);
        ordersTable.getColumnModel().getColumn(6).setPreferredWidth(83);
        ordersTable.getColumnModel().getColumn(7).setPreferredWidth(68);
        ordersTable.getColumnModel().getColumn(6).setCellRenderer(new StatusCellRenderer(false));
        ordersTable.getColumnModel().getColumn(7).setCellRenderer(new StatusCellRenderer(true));
        ordersTable.getSelectionModel().addListSelectionListener(this::orderSelectionChanged);
    }

    private JPanel createEditorCard() {
        JPanel card = createCard();
        card.setLayout(new BorderLayout(0, 10));
        card.setBorder(cardBorder(14, 15, 12, 15));
        JPanel heading = new JPanel();
        heading.setOpaque(false);
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        JLabel eyebrow = new JLabel("ORDER DETAILS");
        eyebrow.setFont(AppTheme.font(10, Font.BOLD));
        eyebrow.setForeground(AppTheme.BLUE);
        JLabel title = new JLabel("Create or edit");
        title.setFont(AppTheme.font(16, Font.BOLD));
        title.setForeground(AppTheme.TEXT);
        JLabel hint = new JLabel("Select an order to load it here.");
        hint.setFont(AppTheme.font(11, Font.PLAIN));
        hint.setForeground(AppTheme.MUTED_TEXT);
        heading.add(eyebrow);
        heading.add(Box.createVerticalStrut(3));
        heading.add(title);
        heading.add(Box.createVerticalStrut(2));
        heading.add(hint);

        JPanel fields = new JPanel(new GridBagLayout());
        fields.setOpaque(false);
        customerCombo = new JComboBox<CustomerOption>();
        customerCombo.setFont(AppTheme.font(12, Font.PLAIN));
        customerCombo.setPreferredSize(new Dimension(210, 36));
        customerCombo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        customerCombo.addActionListener(event -> updateTotalPreview());
        addField(fields, 0, "Customer", customerCombo);

        weightField = new JTextField();
        styleTextField(weightField);
        weightField.setToolTipText("Enter laundry weight in kilograms");
        weightField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { updateTotalPreview(); }
            public void removeUpdate(DocumentEvent e) { updateTotalPreview(); }
            public void changedUpdate(DocumentEvent e) { updateTotalPreview(); }
        });
        addField(fields, 1, "Weight (kg)", weightField);

        serviceCombo = new JComboBox<String>(new String[]{
            "Regular Wash", "Wash & Dry", "Delicate", "Comforter / Blanket", "Rush Service", "Dry Clean"
        });
        serviceCombo.setFont(AppTheme.font(12, Font.PLAIN));
        serviceCombo.setPreferredSize(new Dimension(210, 36));
        serviceCombo.addActionListener(event -> updateTotalPreview());
        addField(fields, 2, "Service", serviceCombo);

        JPanel addons = new JPanel(new GridLayout(3, 1, 0, 1));
        addons.setOpaque(false);
        fabconCheck = addonCheck("Fabcon  ·  Php 20");
        bleachCheck = addonCheck("Bleach  ·  Php 30");
        extraRinseCheck = addonCheck("Extra rinse  ·  Php 25");
        addons.add(fabconCheck);
        addons.add(bleachCheck);
        addons.add(extraRinseCheck);
        addField(fields, 3, "Add-ons", addons);

        totalPreview = new JLabel("Php 0.00");
        totalPreview.setFont(AppTheme.font(17, Font.BOLD));
        totalPreview.setForeground(AppTheme.BLUE_DARK);
        addField(fields, 4, "Estimated total", totalPreview);

        JPanel actions = new JPanel(new GridLayout(0, 2, 7, 7));
        actions.setOpaque(false);
        actions.setBorder(new EmptyBorder(2, 0, 0, 0));
        addButton = createButton("Add Order", ButtonStyle.PRIMARY);
        addButton.addActionListener(this::addActionPerformed);
        updateButton = createButton("Update Order", ButtonStyle.SECONDARY);
        updateButton.setEnabled(false);
        updateButton.addActionListener(this::updateActionPerformed);
        deleteButton = createButton("Delete Order", ButtonStyle.DANGER);
        deleteButton.setVisible(AuthorizationService.isAllowed(session, Permission.ORDER_DELETE));
        deleteButton.setEnabled(false);
        deleteButton.addActionListener(this::deleteActionPerformed);
        JButton clear = createButton("Clear form", ButtonStyle.SECONDARY);
        clear.addActionListener(event -> clearFields());
        actions.add(addButton);
        actions.add(updateButton);
        actions.add(deleteButton);
        actions.add(clear);

        JPanel body = new JPanel(new BorderLayout(0, 7));
        body.setOpaque(false);
        body.add(fields, BorderLayout.NORTH);
        body.add(actions, BorderLayout.SOUTH);
        feedbackLabel = new JLabel("Select a customer and enter the order details.");
        feedbackLabel.setFont(AppTheme.font(11, Font.PLAIN));
        feedbackLabel.setForeground(AppTheme.MUTED_TEXT);
        feedbackLabel.setBorder(new EmptyBorder(2, 1, 0, 1));

        card.add(heading, BorderLayout.NORTH);
        card.add(body, BorderLayout.CENTER);
        card.add(feedbackLabel, BorderLayout.SOUTH);
        return card;
    }

    private JCheckBox addonCheck(String text) {
        JCheckBox check = new JCheckBox(text);
        check.setFont(AppTheme.font(11, Font.PLAIN));
        check.setForeground(AppTheme.TEXT);
        check.setOpaque(false);
        check.addActionListener(event -> updateTotalPreview());
        return check;
    }

    private void addField(JPanel panel, int row, String caption, Component field) {
        GridBagConstraints label = new GridBagConstraints();
        label.gridx = 0;
        label.gridy = row;
        label.anchor = GridBagConstraints.NORTHWEST;
        label.insets = new Insets(row == 0 ? 4 : 10, 0, 0, 10);
        JLabel text = new JLabel(caption);
        text.setFont(AppTheme.font(11, Font.BOLD));
        text.setForeground(AppTheme.TEXT);
        panel.add(text, label);

        GridBagConstraints control = new GridBagConstraints();
        control.gridx = 1;
        control.gridy = row;
        control.weightx = 1;
        control.fill = GridBagConstraints.HORIZONTAL;
        control.anchor = GridBagConstraints.NORTHWEST;
        control.insets = new Insets(row == 0 ? 0 : 5, 0, 0, 0);
        panel.add(field, control);
    }

    private void configureStyle() {
        // Reserved for small follow-up style adjustments without changing behavior.
    }

    private void loadCustomers() {
        if (!AuthorizationService.requirePermission(session, Permission.ORDER_VIEW, this)) return;
        customerCombo.removeAllItems();
        customerCombo.addItem(CustomerOption.placeholder());
        try (Connection connection = DBconnection.getConnection()) {
            if (connection == null) {
                setFeedback("Database connection unavailable. Customer choices were not loaded.", true);
                return;
            }
            try (PreparedStatement statement = connection.prepareStatement("SELECT id, name FROM customers ORDER BY name");
                 ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    customerCombo.addItem(new CustomerOption(result.getInt("id"), result.getString("name"), true));
                }
            }
            if (customerCombo.getItemCount() == 1) {
                setFeedback("No customers found. Add a customer before creating an order.", true);
            }
        } catch (SQLException exception) {
            setFeedback("Could not load customers: " + exception.getMessage(), true);
        }
    }

    private void loadOrders() {
        if (!AuthorizationService.requirePermission(session, Permission.ORDER_VIEW, this)) return;
        try (Connection connection = DBconnection.getConnection()) {
            if (connection == null) {
                setFeedback("Database connection unavailable. Orders were not loaded.", true);
                return;
            }
            tableModel.setRowCount(0);
            String sql = "SELECT id, customer_id, customer_name, service, weight, total_amount, status, payment_status, addons "
                    + "FROM orders ORDER BY id DESC";
            try (PreparedStatement statement = connection.prepareStatement(sql);
                 ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    tableModel.addRow(new Object[]{
                        result.getInt("id"), result.getInt("customer_id"), result.getString("customer_name"),
                        result.getString("service"), result.getDouble("weight"), result.getDouble("total_amount"),
                        result.getString("status"), result.getString("payment_status"), result.getString("addons")
                    });
                }
            }
            updateTableState();
            setFeedback("Order list is up to date.", false);
        } catch (SQLException exception) {
            tableModel.setRowCount(0);
            updateTableState();
            setFeedback("Could not load orders: " + exception.getMessage(), true);
        }
    }

    private void applySearchFilter() {
        if (sorter == null || searchField == null) return;
        String query = searchField.getText().trim();
        sorter.setRowFilter(query.isEmpty() ? null
                : RowFilter.regexFilter("(?i)" + Pattern.quote(query), 0, 2, 3, 6, 7));
        updateTableState();
    }

    private void updateTableState() {
        if (tableModel == null || ordersTable == null || resultCountLabel == null) return;
        int total = tableModel.getRowCount();
        int shown = ordersTable.getRowCount();
        resultCountLabel.setText(shown == total
                ? total + (total == 1 ? " order" : " orders")
                : "Showing " + shown + " of " + total);
        emptyStateLabel.setText(total == 0
                ? "No orders yet. Create an order to get started."
                : "No orders match your search.");
        tableCardLayout.show(tableCards, shown == 0 ? "EMPTY" : "TABLE");
    }

    private void orderSelectionChanged(ListSelectionEvent event) {
        if (event.getValueIsAdjusting()) return;
        int viewRow = ordersTable.getSelectedRow();
        if (viewRow < 0) {
            selectedOrderId = -1;
            selectedOrderCustomerId = -1;
            if (updateButton != null) updateButton.setEnabled(false);
            if (deleteButton != null) deleteButton.setEnabled(false);
            return;
        }
        int row = ordersTable.convertRowIndexToModel(viewRow);
        selectedOrderId = ((Integer) tableModel.getValueAt(row, 0)).intValue();
        selectedOrderCustomerId = ((Integer) tableModel.getValueAt(row, 1)).intValue();
        selectCustomer(selectedOrderCustomerId, textAt(row, 2));
        weightField.setText(String.valueOf(tableModel.getValueAt(row, 4)));
        serviceCombo.setSelectedItem(tableModel.getValueAt(row, 3));
        String addons = textAt(row, 8);
        fabconCheck.setSelected(addons.contains("Fabcon"));
        bleachCheck.setSelected(addons.contains("Bleach"));
        extraRinseCheck.setSelected(addons.contains("Extra Rinse"));
        addButton.setEnabled(false);
        updateButton.setEnabled(AuthorizationService.isAllowed(session, Permission.ORDER_UPDATE));
        deleteButton.setEnabled(AuthorizationService.isAllowed(session, Permission.ORDER_DELETE));
        setFeedback("Order #" + selectedOrderId + " selected. Update its details or clear the form.", false);
        updateTotalPreview();
    }

    private String textAt(int row, int column) {
        Object value = tableModel.getValueAt(row, column);
        return value == null ? "" : value.toString();
    }

    private void selectCustomer(int id, String name) {
        for (int i = 0; i < customerCombo.getItemCount(); i++) {
            CustomerOption option = customerCombo.getItemAt(i);
            if (option.getId() == id) {
                customerCombo.setSelectedIndex(i);
                return;
            }
        }
        CustomerOption oldCustomer = new CustomerOption(id, name, false);
        customerCombo.addItem(oldCustomer);
        customerCombo.setSelectedItem(oldCustomer);
    }

    private void addActionPerformed(ActionEvent event) {
        if (!AuthorizationService.requirePermission(session, Permission.ORDER_CREATE, this)) return;
        CustomerOption customer = selectedCustomer();
        if (customer == null || customer.getId() <= 0 || !customer.isAvailable()) {
            setFeedback("Select an available customer before adding an order.", true);
            return;
        }
        Double weight = readWeight();
        if (weight == null) return;
        String service = String.valueOf(serviceCombo.getSelectedItem());
        double weightCost = calculateCost(weight.doubleValue(), service);
        double addonCost = calculateAddonCost();
        double total = weightCost + addonCost;
        String addons = buildAddonsString();

        String sql = "INSERT INTO orders (customer_id, customer_name, weight, service, addons, status, weight_cost, addon_cost, total_amount, payment_status) "
                + "VALUES (?, ?, ?, ?, ?, 'Pending', ?, ?, ?, 'Unpaid')";
        try (Connection connection = DBconnection.getConnection()) {
            if (connection == null) {
                setFeedback("Database connection unavailable. Order was not added.", true);
                return;
            }
            if (!customerStillExists(connection, customer.getId())) {
                setFeedback("That customer is no longer available. Refresh and select a customer again.", true);
                loadCustomers();
                return;
            }
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setInt(1, customer.getId());
                statement.setString(2, customer.getName());
                statement.setDouble(3, weight.doubleValue());
                statement.setString(4, service);
                statement.setString(5, addons);
                statement.setDouble(6, weightCost);
                statement.setDouble(7, addonCost);
                statement.setDouble(8, total);
                statement.executeUpdate();
            }
            clearFields();
            loadOrders();
            setFeedback("Order added. Total: Php " + money(total), false);
        } catch (SQLException exception) {
            setFeedback("Could not add order: " + exception.getMessage(), true);
        }
    }

    private void updateActionPerformed(ActionEvent event) {
        if (!AuthorizationService.requirePermission(session, Permission.ORDER_UPDATE, this)) return;
        if (selectedOrderId < 0) {
            setFeedback("Select an order from the list before updating.", true);
            return;
        }
        CustomerOption customer = selectedCustomer();
        if (customer == null || customer.getId() <= 0
                || (!customer.isAvailable() && customer.getId() != selectedOrderCustomerId)) {
            setFeedback("Select an available customer for this order.", true);
            return;
        }
        Double weight = readWeight();
        if (weight == null) return;
        String service = String.valueOf(serviceCombo.getSelectedItem());
        double weightCost = calculateCost(weight.doubleValue(), service);
        double addonCost = calculateAddonCost();
        double total = weightCost + addonCost;
        String addons = buildAddonsString();

        String sql = "UPDATE orders SET customer_id = ?, customer_name = ?, weight = ?, service = ?, addons = ?, "
                + "weight_cost = ?, addon_cost = ?, total_amount = ? WHERE id = ?";
        try (Connection connection = DBconnection.getConnection()) {
            if (connection == null) {
                setFeedback("Database connection unavailable. Order was not updated.", true);
                return;
            }
            boolean unchangedHistoricCustomer = !customer.isAvailable()
                    && customer.getId() == selectedOrderCustomerId;
            if (!unchangedHistoricCustomer && !customerStillExists(connection, customer.getId())) {
                setFeedback("That customer is no longer available. Refresh and select a customer again.", true);
                loadCustomers();
                return;
            }
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setInt(1, customer.getId());
                statement.setString(2, customer.getName());
                statement.setDouble(3, weight.doubleValue());
                statement.setString(4, service);
                statement.setString(5, addons);
                statement.setDouble(6, weightCost);
                statement.setDouble(7, addonCost);
                statement.setDouble(8, total);
                statement.setInt(9, selectedOrderId);
                if (statement.executeUpdate() == 0) {
                    setFeedback("That order is no longer available. Refresh and try again.", true);
                    return;
                }
            }
            clearFields();
            loadOrders();
            setFeedback("Order updated. Total: Php " + money(total), false);
        } catch (SQLException exception) {
            setFeedback("Could not update order: " + exception.getMessage(), true);
        }
    }

    /** Rejects staff before confirmation or any order database operation. */
    private void deleteActionPerformed(ActionEvent event) {
        if (!AuthorizationService.requirePermission(session, Permission.ORDER_DELETE, this)) return;
        if (selectedOrderId < 0) {
            setFeedback("Select an order from the list before deleting.", true);
            return;
        }
        int confirm = javax.swing.JOptionPane.showConfirmDialog(
                this, "Delete order #" + selectedOrderId + "? This cannot be undone.",
                "Delete order", javax.swing.JOptionPane.YES_NO_OPTION,
                javax.swing.JOptionPane.WARNING_MESSAGE);
        if (confirm != javax.swing.JOptionPane.YES_OPTION) return;

        String sql = "DELETE FROM orders WHERE id = ?";
        try (Connection connection = DBconnection.getConnection()) {
            if (connection == null) {
                setFeedback("Database connection unavailable. Order was not deleted.", true);
                return;
            }
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setInt(1, selectedOrderId);
                if (statement.executeUpdate() == 0) {
                    setFeedback("That order is no longer available. Refresh and try again.", true);
                    return;
                }
            }
            clearFields();
            loadOrders();
            setFeedback("Order deleted successfully.", false);
        } catch (SQLException exception) {
            setFeedback("Could not delete order: " + exception.getMessage(), true);
        }
    }

    private CustomerOption selectedCustomer() {
        Object selected = customerCombo.getSelectedItem();
        return selected instanceof CustomerOption ? (CustomerOption) selected : null;
    }

    private boolean customerStillExists(Connection connection, int id) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("SELECT id FROM customers WHERE id = ?")) {
            statement.setInt(1, id);
            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }
        }
    }

    private Double readWeight() {
        String text = weightField.getText().trim();
        if (text.isEmpty()) {
            setFeedback("Enter the order weight in kilograms.", true);
            weightField.requestFocusInWindow();
            return null;
        }
        try {
            return Double.valueOf(Double.parseDouble(text));
        } catch (NumberFormatException exception) {
            setFeedback("Enter a valid numeric weight.", true);
            weightField.requestFocusInWindow();
            return null;
        }
    }

    private double calculateCost(double weight, String service) {
        double rate;
        switch (service) {
            case "Regular Wash": rate = 30; break;
            case "Wash & Dry": rate = 50; break;
            case "Delicate": rate = 60; break;
            case "Comforter / Blanket": rate = 80; break;
            case "Rush Service": rate = 70; break;
            case "Dry Clean": rate = 90; break;
            default: rate = 30;
        }
        return weight * rate;
    }

    private double calculateAddonCost() {
        double cost = 0;
        if (fabconCheck.isSelected()) cost += 20;
        if (bleachCheck.isSelected()) cost += 30;
        if (extraRinseCheck.isSelected()) cost += 25;
        return cost;
    }

    private String buildAddonsString() {
        StringBuilder value = new StringBuilder();
        if (fabconCheck.isSelected()) value.append("Fabcon,");
        if (bleachCheck.isSelected()) value.append("Bleach,");
        if (extraRinseCheck.isSelected()) value.append("Extra Rinse,");
        return value.length() == 0 ? "" : value.substring(0, value.length() - 1);
    }

    private void updateTotalPreview() {
        if (totalPreview == null || weightField == null || serviceCombo == null
                || fabconCheck == null || bleachCheck == null || extraRinseCheck == null) return;
        try {
            double weight = Double.parseDouble(weightField.getText().trim());
            totalPreview.setText("Php " + money(calculateCost(weight, String.valueOf(serviceCombo.getSelectedItem()))
                    + calculateAddonCost()));
        } catch (NumberFormatException exception) {
            totalPreview.setText("Php 0.00");
        }
    }

    private String money(double amount) {
        return String.format(java.util.Locale.US, "%,.2f", amount);
    }

    private void clearFields() {
        selectedOrderId = -1;
        selectedOrderCustomerId = -1;
        ordersTable.clearSelection();
        addButton.setEnabled(true);
        updateButton.setEnabled(false);
        deleteButton.setEnabled(false);
        if (customerCombo.getItemCount() > 0) customerCombo.setSelectedIndex(0);
        weightField.setText("");
        serviceCombo.setSelectedIndex(0);
        fabconCheck.setSelected(false);
        bleachCheck.setSelected(false);
        extraRinseCheck.setSelected(false);
        updateTotalPreview();
        setFeedback("Select a customer and enter the order details.", false);
    }

    private void setFeedback(String message, boolean error) {
        if (feedbackLabel == null) return;
        feedbackLabel.setText(message);
        feedbackLabel.setForeground(error ? DANGER : AppTheme.MUTED_TEXT);
    }

    private void styleTextField(JTextField field) {
        field.setFont(AppTheme.font(12, Font.PLAIN));
        field.setForeground(AppTheme.TEXT);
        field.setBackground(Color.WHITE);
        field.setCaretColor(AppTheme.BLUE);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppTheme.BORDER),
                new EmptyBorder(0, 10, 0, 10)));
        field.setPreferredSize(new Dimension(180, 36));
    }

    private JPanel createCard() {
        JPanel card = new JPanel();
        card.setBackground(AppTheme.SURFACE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppTheme.BORDER),
                new EmptyBorder(1, 1, 1, 1)));
        return card;
    }

    private javax.swing.border.Border cardBorder(int top, int left, int bottom, int right) {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppTheme.BORDER),
                new EmptyBorder(top, left, bottom, right));
    }

    private JButton createButton(String text, ButtonStyle style) {
        JButton button = new JButton(text);
        button.setFont(AppTheme.font(11, Font.BOLD));
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(128, 36));
        button.setMinimumSize(new Dimension(100, 34));
        Color border = style == ButtonStyle.PRIMARY ? AppTheme.BLUE
                : style == ButtonStyle.DANGER ? DANGER : AppTheme.BORDER;
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(border), new EmptyBorder(0, 6, 0, 6)));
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
        loadCustomers();
        loadOrders();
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
        if (!AuthorizationService.requirePermission(session, Permission.REPORTS_VIEW, this)) return;
        ReportsForm next = new ReportsForm(session);
        next.setVisible(true);
        dispose();
    }

    private void backActionPerformed(ActionEvent event) {
        dashboardActionPerformed(event);
    }

    private void logoutActionPerformed(ActionEvent event) {
        int choice = javax.swing.JOptionPane.showConfirmDialog(
                this, "Are you sure you want to log out?", "Log out",
                javax.swing.JOptionPane.YES_NO_OPTION);
        if (choice == javax.swing.JOptionPane.YES_OPTION) {
            if (session != null) session.invalidate();
            LoginForm login = new LoginForm();
            login.setVisible(true);
            dispose();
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
            java.util.logging.Logger.getLogger(OrderForm.class.getName())
                    .log(java.util.logging.Level.SEVERE, null, exception);
        }
        java.awt.EventQueue.invokeLater(new Runnable() {
            @Override
            public void run() {
                SessionGuard.openLogin();
            }
        });
    }

    private enum ButtonStyle { PRIMARY, SECONDARY, DANGER }

    private static final class CustomerOption {
        private final int id;
        private final String name;
        private final boolean available;

        private CustomerOption(int id, String name, boolean available) {
            this.id = id;
            this.name = name == null ? "" : name;
            this.available = available;
        }

        private static CustomerOption placeholder() {
            return new CustomerOption(0, "Select a customer", false);
        }

        private int getId() { return id; }
        private String getName() { return name; }
        private boolean isAvailable() { return available; }

        @Override
        public String toString() {
            return available || id == 0 ? name : name + " (not in customer list)";
        }
    }

    private static final class StatusCellRenderer extends JLabel implements javax.swing.table.TableCellRenderer {
        private final boolean payment;

        private StatusCellRenderer(boolean payment) {
            this.payment = payment;
            setOpaque(true);
            setFont(AppTheme.font(10, Font.BOLD));
            setHorizontalAlignment(SwingConstants.CENTER);
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createEmptyBorder(4, 4, 4, 4),
                    BorderFactory.createLineBorder(AppTheme.BORDER)));
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean selected, boolean focused, int row, int column) {
            String status = value == null ? "" : value.toString();
            setText(status);
            if (selected) {
                setBackground(AppTheme.BLUE_LIGHT);
                setForeground(AppTheme.TEXT);
            } else if ((payment && "Paid".equalsIgnoreCase(status))
                    || (!payment && ("Ready".equalsIgnoreCase(status) || "Claimed".equalsIgnoreCase(status)))) {
                setBackground(new Color(232, 246, 239));
                setForeground(SUCCESS);
            } else if (!payment && ("Washing".equalsIgnoreCase(status) || "Drying".equalsIgnoreCase(status))) {
                setBackground(AppTheme.BLUE_LIGHT);
                setForeground(AppTheme.BLUE_DARK);
            } else if ("Pending".equalsIgnoreCase(status) || "Unpaid".equalsIgnoreCase(status)) {
                setBackground(new Color(253, 246, 231));
                setForeground(WARNING);
            } else {
                setBackground(Color.WHITE);
                setForeground(AppTheme.MUTED_TEXT);
            }
            return this;
        }
    }
}

