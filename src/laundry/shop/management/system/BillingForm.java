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
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;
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

/** Billing screen built in Java for the NetBeans Ant project. */
public class BillingForm extends javax.swing.JFrame {

    private static final Color SUCCESS = new Color(43, 126, 91);
    private static final Color WARNING = new Color(166, 111, 31);
    private static final Color DANGER = new Color(173, 55, 62);

    private final UserSession session;
    private DefaultTableModel tableModel;
    private JTable billingTable;
    private TableRowSorter<DefaultTableModel> sorter;
    private JPanel tableCards;
    private java.awt.CardLayout tableCardLayout;
    private JTextField searchField;
    private JLabel resultCountLabel;
    private JLabel emptyStateLabel;
    private JLabel feedbackLabel;
    private JLabel orderIdValue;
    private JLabel customerValue;
    private JLabel serviceValue;
    private JLabel weightValue;
    private JLabel addonsValue;
    private JLabel weightCostValue;
    private JLabel addonCostValue;
    private JLabel totalValue;
    private JLabel paymentStatusValue;
    private JButton markPaidButton;
    private int currentOrderId = -1;

    public BillingForm() {
        this(null);
    }

    public BillingForm(UserSession session) {
        this.session = session;
        if (!SessionGuard.requireValidSession(session, this)) {
            return;
        }

        tableModel = new DefaultTableModel(
                new Object[]{"Order ID", "Customer", "Service", "Total amount", "Payment status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int column) {
                if (column == 0) return Integer.class;
                if (column == 3) return BigDecimal.class;
                return String.class;
            }
        };
        billingTable = new JTable(tableModel);
        sorter = new TableRowSorter<DefaultTableModel>(tableModel);
        tableCardLayout = new java.awt.CardLayout();
        tableCards = new JPanel(tableCardLayout);

        buildInterface();
        loadOrders();
        clearOrderDetails();
    }

    public UserSession getSession() {
        return session;
    }

    private void buildInterface() {
        setTitle("Laundry Shop Management System | Billing");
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
                session, "Billing",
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

        JButton back = new JButton("\u2190  Dashboard");
        back.setFont(AppTheme.font(11, Font.BOLD));
        back.setForeground(AppTheme.BLUE_DARK);
        back.setBorder(BorderFactory.createEmptyBorder(0, 0, 4, 0));
        back.setContentAreaFilled(false);
        back.setFocusPainted(false);
        back.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        back.setAlignmentX(Component.LEFT_ALIGNMENT);
        back.addActionListener(this::backActionPerformed);

        JLabel eyebrow = new JLabel("PAYMENTS");
        eyebrow.setFont(AppTheme.font(10, Font.BOLD));
        eyebrow.setForeground(AppTheme.BLUE);
        JLabel title = new JLabel("Billing Management");
        title.setFont(AppTheme.font(26, Font.BOLD));
        title.setForeground(AppTheme.TEXT);
        JLabel subtitle = new JLabel("Review order charges and record completed payments.");
        subtitle.setFont(AppTheme.font(13, Font.PLAIN));
        subtitle.setForeground(AppTheme.MUTED_TEXT);

        titleStack.add(back);
        titleStack.add(eyebrow);
        titleStack.add(Box.createVerticalStrut(3));
        titleStack.add(title);
        titleStack.add(Box.createVerticalStrut(2));
        titleStack.add(subtitle);
        heading.add(titleStack, BorderLayout.NORTH);
        heading.add(createToolbar(), BorderLayout.CENTER);
        return heading;
    }

    private JPanel createToolbar() {
        JPanel toolbar = new JPanel(new BorderLayout(12, 0));
        toolbar.setOpaque(false);
        JLabel label = new JLabel("Search billing");
        label.setFont(AppTheme.font(12, Font.BOLD));
        label.setForeground(AppTheme.TEXT);
        searchField = new JTextField();
        styleTextField(searchField);
        searchField.setToolTipText("Search by order ID, customer, service, or payment status");
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent event) { applySearchFilter(); }
            public void removeUpdate(DocumentEvent event) { applySearchFilter(); }
            public void changedUpdate(DocumentEvent event) { applySearchFilter(); }
        });

        JPanel group = new JPanel(new BorderLayout(10, 0));
        group.setOpaque(false);
        group.add(label, BorderLayout.WEST);
        group.add(searchField, BorderLayout.CENTER);
        JButton refresh = createButton("Refresh", ButtonStyle.SECONDARY);
        refresh.addActionListener(event -> loadOrders());
        toolbar.add(group, BorderLayout.CENTER);
        toolbar.add(refresh, BorderLayout.EAST);
        return toolbar;
    }

    private JSplitPane createWorkspace() {
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, createTableCard(), createDetailsCard());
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
        JLabel title = new JLabel("Orders for billing");
        title.setFont(AppTheme.font(15, Font.BOLD));
        title.setForeground(AppTheme.TEXT);
        resultCountLabel = new JLabel("Loading orders...");
        resultCountLabel.setFont(AppTheme.font(11, Font.PLAIN));
        resultCountLabel.setForeground(AppTheme.MUTED_TEXT);
        resultCountLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        heading.add(title, BorderLayout.WEST);
        heading.add(resultCountLabel, BorderLayout.EAST);

        configureTable();
        JScrollPane scroll = new JScrollPane(billingTable);
        scroll.setBorder(BorderFactory.createLineBorder(AppTheme.BORDER));
        scroll.getViewport().setBackground(Color.WHITE);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        emptyStateLabel = new JLabel("", SwingConstants.CENTER);
        emptyStateLabel.setFont(AppTheme.font(13, Font.PLAIN));
        emptyStateLabel.setForeground(AppTheme.MUTED_TEXT);
        emptyStateLabel.setBorder(new EmptyBorder(24, 16, 24, 16));
        tableCards.setBackground(Color.WHITE);
        tableCards.add(scroll, "TABLE");
        tableCards.add(emptyStateLabel, "EMPTY");

        card.add(heading, BorderLayout.NORTH);
        card.add(tableCards, BorderLayout.CENTER);
        return card;
    }

    private void configureTable() {
        billingTable.setRowSorter(sorter);
        billingTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        billingTable.setRowHeight(36);
        billingTable.setFont(AppTheme.font(12, Font.PLAIN));
        billingTable.setForeground(AppTheme.TEXT);
        billingTable.setBackground(Color.WHITE);
        billingTable.setSelectionBackground(AppTheme.BLUE_LIGHT);
        billingTable.setSelectionForeground(AppTheme.TEXT);
        billingTable.setGridColor(AppTheme.BORDER);
        billingTable.setShowVerticalLines(false);
        billingTable.setShowHorizontalLines(true);
        billingTable.setFillsViewportHeight(true);
        billingTable.setIntercellSpacing(new Dimension(0, 1));
        billingTable.setAutoCreateRowSorter(false);
        billingTable.getTableHeader().setFont(AppTheme.font(11, Font.BOLD));
        billingTable.getTableHeader().setForeground(AppTheme.MUTED_TEXT);
        billingTable.getTableHeader().setBackground(new Color(248, 250, 252));
        billingTable.getTableHeader().setPreferredSize(new Dimension(0, 38));
        billingTable.getTableHeader().setReorderingAllowed(false);

        DefaultTableCellRenderer normal = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean selected, boolean focused, int row, int column) {
                Component component = super.getTableCellRendererComponent(
                        table, value, selected, focused, row, column);
                if (!selected) {
                    component.setBackground(row % 2 == 0 ? Color.WHITE : new Color(250, 251, 253));
                    component.setForeground(AppTheme.TEXT);
                }
                setBorder(new EmptyBorder(0, column == 0 ? 10 : 8, 0, 8));
                if (column == 3 && value instanceof BigDecimal) {
                    setHorizontalAlignment(SwingConstants.RIGHT);
                    setText("Php " + formatAmount((BigDecimal) value));
                } else {
                    setHorizontalAlignment(SwingConstants.LEFT);
                }
                return component;
            }
        };
        for (int column = 0; column < billingTable.getColumnModel().getColumnCount(); column++) {
            billingTable.getColumnModel().getColumn(column).setCellRenderer(normal);
        }
        billingTable.getColumnModel().getColumn(0).setPreferredWidth(75);
        billingTable.getColumnModel().getColumn(1).setPreferredWidth(175);
        billingTable.getColumnModel().getColumn(2).setPreferredWidth(135);
        billingTable.getColumnModel().getColumn(3).setPreferredWidth(120);
        billingTable.getColumnModel().getColumn(4).setPreferredWidth(115);
        billingTable.getColumnModel().getColumn(4).setCellRenderer(new PaymentStatusRenderer());
        billingTable.getSelectionModel().addListSelectionListener(this::orderSelectionChanged);
    }

    private JPanel createDetailsCard() {
        JPanel card = createCard();
        card.setLayout(new BorderLayout(0, 10));
        card.setBorder(cardBorder(14, 16, 12, 16));

        JPanel heading = new JPanel();
        heading.setOpaque(false);
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        JLabel eyebrow = new JLabel("SELECTED ORDER");
        eyebrow.setFont(AppTheme.font(10, Font.BOLD));
        eyebrow.setForeground(AppTheme.BLUE);
        JLabel title = new JLabel("Billing details");
        title.setFont(AppTheme.font(17, Font.BOLD));
        title.setForeground(AppTheme.TEXT);
        JLabel subtitle = new JLabel("Stored order charges and payment status.");
        subtitle.setFont(AppTheme.font(11, Font.PLAIN));
        subtitle.setForeground(AppTheme.MUTED_TEXT);
        heading.add(eyebrow);
        heading.add(Box.createVerticalStrut(4));
        heading.add(title);
        heading.add(Box.createVerticalStrut(3));
        heading.add(subtitle);

        JPanel details = new JPanel(new GridBagLayout());
        details.setOpaque(false);
        orderIdValue = detailValue("Select an order");
        customerValue = detailValue("—");
        serviceValue = detailValue("—");
        weightValue = detailValue("—");
        addonsValue = detailValue("—");
        weightCostValue = detailValue("—");
        addonCostValue = detailValue("—");
        addDetail(details, 0, "Order ID", orderIdValue);
        addDetail(details, 1, "Customer", customerValue);
        addDetail(details, 2, "Service", serviceValue);
        addDetail(details, 3, "Weight", weightValue);
        addDetail(details, 4, "Add-ons", addonsValue);
        addDetail(details, 5, "Weight cost", weightCostValue);
        addDetail(details, 6, "Add-on cost", addonCostValue);

        JPanel paymentSummary = new JPanel(new BorderLayout(0, 6));
        paymentSummary.setBackground(AppTheme.BLUE_LIGHT);
        paymentSummary.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(205, 222, 243)),
                new EmptyBorder(10, 12, 10, 12)));
        JLabel totalCaption = new JLabel("TOTAL AMOUNT");
        totalCaption.setFont(AppTheme.font(9, Font.BOLD));
        totalCaption.setForeground(AppTheme.BLUE_DARK);
        totalValue = new JLabel("—");
        totalValue.setFont(AppTheme.font(21, Font.BOLD));
        totalValue.setForeground(AppTheme.NAVY);
        JPanel totalStack = new JPanel(new BorderLayout(0, 2));
        totalStack.setOpaque(false);
        totalStack.add(totalCaption, BorderLayout.NORTH);
        totalStack.add(totalValue, BorderLayout.CENTER);
        paymentStatusValue = new JLabel("Select an order");
        paymentStatusValue.setFont(AppTheme.font(11, Font.BOLD));
        paymentStatusValue.setForeground(AppTheme.MUTED_TEXT);
        paymentSummary.add(totalStack, BorderLayout.CENTER);
        paymentSummary.add(paymentStatusValue, BorderLayout.EAST);

        markPaidButton = createButton("Mark as Paid", ButtonStyle.PRIMARY);
        markPaidButton.setEnabled(false);
        markPaidButton.addActionListener(this::mpbtnActionPerformed);
        JPanel actionPanel = new JPanel(new BorderLayout(0, 7));
        actionPanel.setOpaque(false);
        JLabel actionHint = new JLabel("Records the selected order as paid.");
        actionHint.setFont(AppTheme.font(10, Font.PLAIN));
        actionHint.setForeground(AppTheme.MUTED_TEXT);
        actionPanel.add(actionHint, BorderLayout.NORTH);
        actionPanel.add(markPaidButton, BorderLayout.CENTER);

        JPanel lower = new JPanel(new BorderLayout(0, 9));
        lower.setOpaque(false);
        lower.add(paymentSummary, BorderLayout.NORTH);
        lower.add(actionPanel, BorderLayout.CENTER);
        feedbackLabel = new JLabel("Choose an order to review its billing details.");
        feedbackLabel.setFont(AppTheme.font(11, Font.PLAIN));
        feedbackLabel.setForeground(AppTheme.MUTED_TEXT);
        feedbackLabel.setBorder(new EmptyBorder(2, 1, 0, 1));
        lower.add(feedbackLabel, BorderLayout.SOUTH);

        card.add(heading, BorderLayout.NORTH);
        card.add(details, BorderLayout.CENTER);
        card.add(lower, BorderLayout.SOUTH);
        return card;
    }

    private JLabel detailValue(String value) {
        JLabel label = new JLabel(value);
        label.setFont(AppTheme.font(12, Font.PLAIN));
        label.setForeground(AppTheme.TEXT);
        return label;
    }

    private void addDetail(JPanel panel, int row, String caption, JLabel value) {
        GridBagConstraints labelConstraints = new GridBagConstraints();
        labelConstraints.gridx = 0;
        labelConstraints.gridy = row;
        labelConstraints.anchor = GridBagConstraints.NORTHWEST;
        labelConstraints.insets = new Insets(row == 0 ? 4 : 10, 0, 0, 10);
        JLabel label = new JLabel(caption);
        label.setFont(AppTheme.font(11, Font.BOLD));
        label.setForeground(AppTheme.MUTED_TEXT);
        panel.add(label, labelConstraints);

        GridBagConstraints valueConstraints = new GridBagConstraints();
        valueConstraints.gridx = 1;
        valueConstraints.gridy = row;
        valueConstraints.weightx = 1;
        valueConstraints.fill = GridBagConstraints.HORIZONTAL;
        valueConstraints.anchor = GridBagConstraints.NORTHWEST;
        valueConstraints.insets = new Insets(row == 0 ? 4 : 10, 0, 0, 0);
        panel.add(value, valueConstraints);
    }

    private void loadOrders() {
        if (!AuthorizationService.requirePermission(session, Permission.BILLING_VIEW, this)) {
            return;
        }
        try (Connection connection = DBconnection.getConnection()) {
            if (connection == null) {
                tableModel.setRowCount(0);
                updateTableState();
                setFeedback("Database connection unavailable. Billing orders were not loaded.", true);
                return;
            }
            tableModel.setRowCount(0);
            String sql = "SELECT id, customer_name, service, total_amount, payment_status FROM orders ORDER BY id DESC";
            try (PreparedStatement statement = connection.prepareStatement(sql);
                 ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    tableModel.addRow(new Object[]{
                        result.getInt("id"),
                        result.getString("customer_name"),
                        result.getString("service"),
                        result.getBigDecimal("total_amount"),
                        result.getString("payment_status")
                    });
                }
            }
            currentOrderId = -1;
            clearOrderDetails();
            updateTableState();
            setFeedback("Billing list is up to date.", false);
        } catch (SQLException exception) {
            tableModel.setRowCount(0);
            currentOrderId = -1;
            clearOrderDetails();
            updateTableState();
            setFeedback("Could not load billing orders: " + exception.getMessage(), true);
        }
    }

    private void applySearchFilter() {
        if (sorter == null || searchField == null) {
            return;
        }
        String query = searchField.getText().trim();
        sorter.setRowFilter(query.isEmpty() ? null
                : RowFilter.regexFilter("(?i)" + Pattern.quote(query), 0, 1, 2, 4));
        updateTableState();
    }

    private void updateTableState() {
        if (tableModel == null || billingTable == null || resultCountLabel == null) {
            return;
        }
        int total = tableModel.getRowCount();
        int shown = billingTable.getRowCount();
        resultCountLabel.setText(shown == total
                ? total + (total == 1 ? " order" : " orders")
                : "Showing " + shown + " of " + total);
        emptyStateLabel.setText(total == 0
                ? "No orders are available for billing."
                : "No orders match your search.");
        tableCardLayout.show(tableCards, shown == 0 ? "EMPTY" : "TABLE");
    }

    private void orderSelectionChanged(ListSelectionEvent event) {
        if (event.getValueIsAdjusting()) {
            return;
        }
        int viewRow = billingTable.getSelectedRow();
        if (viewRow < 0) {
            currentOrderId = -1;
            clearOrderDetails();
            return;
        }
        int modelRow = billingTable.convertRowIndexToModel(viewRow);
        currentOrderId = ((Integer) tableModel.getValueAt(modelRow, 0)).intValue();
        loadOrderDetails(currentOrderId);
    }

    private void loadOrderDetails(int orderId) {
        if (!AuthorizationService.requirePermission(session, Permission.BILLING_VIEW, this)) {
            return;
        }
        markPaidButton.setEnabled(false);
        String sql = "SELECT * FROM orders WHERE id = ?";
        try (Connection connection = DBconnection.getConnection()) {
            if (connection == null) {
                setFeedback("Database connection unavailable. Order billing details were not loaded.", true);
                return;
            }
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setInt(1, orderId);
                try (ResultSet result = statement.executeQuery()) {
                    if (!result.next()) {
                        currentOrderId = -1;
                        clearOrderDetails();
                        setFeedback("That order is no longer available. Refresh the billing list.", true);
                        return;
                    }
                    currentOrderId = result.getInt("id");
                    orderIdValue.setText(String.valueOf(currentOrderId));
                    customerValue.setText(valueOrDash(result.getString("customer_name")));
                    serviceValue.setText(valueOrDash(result.getString("service")));
                    BigDecimal weight = result.getBigDecimal("weight");
                    weightValue.setText(weight == null ? "—" : weight.toPlainString() + " kg");
                    addonsValue.setText(valueOrDash(result.getString("addons")));
                    weightCostValue.setText(formatMoney(result.getBigDecimal("weight_cost")));
                    addonCostValue.setText(formatMoney(result.getBigDecimal("addon_cost")));
                    totalValue.setText(formatMoney(result.getBigDecimal("total_amount")));
                    setPaymentStatus(result.getString("payment_status"));
                    markPaidButton.setEnabled(true);
                    setFeedback("Order #" + currentOrderId + " selected.", false);
                }
            }
        } catch (SQLException exception) {
            setFeedback("Could not load order billing details: " + exception.getMessage(), true);
        }
    }

    private String valueOrDash(String value) {
        return value == null || value.trim().isEmpty() ? "—" : value;
    }

    private String formatMoney(BigDecimal amount) {
        return amount == null ? "Php 0.00" : "Php " + formatAmount(amount);
    }

    private String formatAmount(BigDecimal amount) {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.US);
        DecimalFormat format = new DecimalFormat("#,##0.00", symbols);
        format.setGroupingUsed(true);
        return format.format(amount);
    }

    private void setPaymentStatus(String status) {
        String text = valueOrDash(status);
        paymentStatusValue.setText(text);
        if ("Paid".equalsIgnoreCase(status)) {
            paymentStatusValue.setForeground(SUCCESS);
        } else if ("Unpaid".equalsIgnoreCase(status)) {
            paymentStatusValue.setForeground(WARNING);
        } else {
            paymentStatusValue.setForeground(AppTheme.MUTED_TEXT);
        }
    }

    private void clearOrderDetails() {
        if (orderIdValue == null) {
            return;
        }
        orderIdValue.setText("Select an order");
        customerValue.setText("—");
        serviceValue.setText("—");
        weightValue.setText("—");
        addonsValue.setText("—");
        weightCostValue.setText("—");
        addonCostValue.setText("—");
        totalValue.setText("—");
        setPaymentStatus(null);
        markPaidButton.setEnabled(false);
    }

    private void mpbtnActionPerformed(ActionEvent event) {
        if (!AuthorizationService.requirePermission(session, Permission.BILLING_PAYMENT_UPDATE, this)) {
            return;
        }
        if (currentOrderId <= 0) {
            setFeedback("Select an order before recording payment.", true);
            return;
        }

        final int paidOrderId = currentOrderId;
        String sql = "UPDATE orders SET payment_status = 'Paid' WHERE id = ?";
        try (Connection connection = DBconnection.getConnection()) {
            if (connection == null) {
                setFeedback("Database connection unavailable. Payment status was not changed.", true);
                return;
            }
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setInt(1, paidOrderId);
                int changed = statement.executeUpdate();
                if (changed == 0) {
                    setFeedback("That order is no longer available. Refresh the billing list.", true);
                    loadOrders();
                    return;
                }
            }
            setPaymentStatus("Paid");
            updateTablePaymentStatus(paidOrderId, "Paid");
            setFeedback("Payment for order #" + paidOrderId + " marked as Paid.", false);
            javax.swing.JOptionPane.showMessageDialog(this, "Payment marked as PAID!");
        } catch (SQLException exception) {
            setFeedback("Could not update payment status: " + exception.getMessage(), true);
        }
    }

    private void updateTablePaymentStatus(int orderId, String status) {
        for (int row = 0; row < tableModel.getRowCount(); row++) {
            if (((Integer) tableModel.getValueAt(row, 0)).intValue() == orderId) {
                tableModel.setValueAt(status, row, 4);
                return;
            }
        }
    }

    private void setFeedback(String message, boolean error) {
        if (feedbackLabel == null) {
            return;
        }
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
        button.setPreferredSize(new Dimension(138, 37));
        button.setMinimumSize(new Dimension(110, 35));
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
        loadOrders();
    }

    private void reportsActionPerformed(ActionEvent event) {
        if (!AuthorizationService.requirePermission(session, Permission.REPORTS_VIEW, this)) {
            return;
        }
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
            if (session != null) {
                session.invalidate();
            }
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
            java.util.logging.Logger.getLogger(BillingForm.class.getName())
                    .log(java.util.logging.Level.SEVERE, null, exception);
        }
        java.awt.EventQueue.invokeLater(new Runnable() {
            @Override
            public void run() {
                SessionGuard.openLogin();
            }
        });
    }

    private enum ButtonStyle { PRIMARY, SECONDARY }

    private static final class PaymentStatusRenderer extends JLabel implements javax.swing.table.TableCellRenderer {
        private PaymentStatusRenderer() {
            setOpaque(true);
            setFont(AppTheme.font(11, Font.BOLD));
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
            } else if ("Paid".equalsIgnoreCase(status)) {
                setBackground(new Color(232, 246, 239));
                setForeground(SUCCESS);
            } else if ("Unpaid".equalsIgnoreCase(status)) {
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

