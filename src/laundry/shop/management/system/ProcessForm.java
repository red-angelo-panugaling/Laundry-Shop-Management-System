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

/** Order processing screen built in Java for the NetBeans Ant project. */
public class ProcessForm extends javax.swing.JFrame {

    private static final String STATUS_PENDING = "Pending";
    private static final String STATUS_WASHING = "Washing";
    private static final String STATUS_DRYING = "Drying";
    private static final String STATUS_READY = "Ready";
    private static final String STATUS_CLAIMED = "Claimed";

    private static final Color SUCCESS = new Color(43, 126, 91);
    private static final Color WARNING = new Color(166, 111, 31);
    private static final Color DANGER = new Color(173, 55, 62);

    private final UserSession session;
    private DefaultTableModel tableModel;
    private JTable ordersTable;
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
    private JLabel amountValue;
    private JLabel paymentValue;
    private JLabel statusValue;
    private JButton washingButton;
    private JButton dryingButton;
    private JButton readyButton;
    private JButton claimedButton;
    private int selectedOrderId = -1;

    public ProcessForm() {
        this(null);
    }

    public ProcessForm(UserSession session) {
        this.session = session;
        if (!SessionGuard.requireValidSession(session, this)) {
            return;
        }

        tableModel = new DefaultTableModel(
                new Object[]{"Order ID", "Customer", "Current status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int column) {
                return column == 0 ? Integer.class : String.class;
            }
        };
        ordersTable = new JTable(tableModel);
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
        setTitle("Laundry Shop Management System | Processing");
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
                session, "Processing",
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

        JLabel eyebrow = new JLabel("OPERATIONS");
        eyebrow.setFont(AppTheme.font(10, Font.BOLD));
        eyebrow.setForeground(AppTheme.BLUE);
        JLabel title = new JLabel("Processing Management");
        title.setFont(AppTheme.font(26, Font.BOLD));
        title.setForeground(AppTheme.TEXT);
        JLabel subtitle = new JLabel("Track active orders and update their processing status.");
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
        JLabel label = new JLabel("Search orders");
        label.setFont(AppTheme.font(12, Font.BOLD));
        label.setForeground(AppTheme.TEXT);

        searchField = new JTextField();
        styleTextField(searchField);
        searchField.setToolTipText("Search by order ID, customer, or current status");
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent event) { applySearchFilter(); }
            public void removeUpdate(DocumentEvent event) { applySearchFilter(); }
            public void changedUpdate(DocumentEvent event) { applySearchFilter(); }
        });

        JPanel searchGroup = new JPanel(new BorderLayout(10, 0));
        searchGroup.setOpaque(false);
        searchGroup.add(label, BorderLayout.WEST);
        searchGroup.add(searchField, BorderLayout.CENTER);

        JButton refresh = createButton("Refresh", ButtonStyle.SECONDARY);
        refresh.addActionListener(event -> loadOrders());
        toolbar.add(searchGroup, BorderLayout.CENTER);
        toolbar.add(refresh, BorderLayout.EAST);
        return toolbar;
    }

    private JSplitPane createWorkspace() {
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, createTableCard(), createDetailsCard());
        split.setBorder(BorderFactory.createEmptyBorder());
        split.setOpaque(false);
        split.setDividerSize(11);
        split.setResizeWeight(0.61);
        split.setContinuousLayout(true);
        split.setOneTouchExpandable(false);
        split.setDividerLocation(0.61);
        return split;
    }

    private JPanel createTableCard() {
        JPanel card = createCard();
        card.setLayout(new BorderLayout(0, 10));
        card.setBorder(cardBorder(14, 14, 12, 14));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel title = new JLabel("Active orders");
        title.setFont(AppTheme.font(15, Font.BOLD));
        title.setForeground(AppTheme.TEXT);
        resultCountLabel = new JLabel("Loading orders...");
        resultCountLabel.setFont(AppTheme.font(11, Font.PLAIN));
        resultCountLabel.setForeground(AppTheme.MUTED_TEXT);
        resultCountLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        header.add(title, BorderLayout.WEST);
        header.add(resultCountLabel, BorderLayout.EAST);

        configureTable();
        JScrollPane tableScroll = new JScrollPane(ordersTable);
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

        card.add(header, BorderLayout.NORTH);
        card.add(tableCards, BorderLayout.CENTER);
        return card;
    }

    private void configureTable() {
        ordersTable.setRowSorter(sorter);
        ordersTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        ordersTable.setRowHeight(36);
        ordersTable.setFont(AppTheme.font(12, Font.PLAIN));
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
        ordersTable.getTableHeader().setFont(AppTheme.font(11, Font.BOLD));
        ordersTable.getTableHeader().setForeground(AppTheme.MUTED_TEXT);
        ordersTable.getTableHeader().setBackground(new Color(248, 250, 252));
        ordersTable.getTableHeader().setPreferredSize(new Dimension(0, 38));
        ordersTable.getTableHeader().setReorderingAllowed(false);

        DefaultTableCellRenderer cellRenderer = new DefaultTableCellRenderer() {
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
                return component;
            }
        };
        for (int column = 0; column < ordersTable.getColumnModel().getColumnCount(); column++) {
            ordersTable.getColumnModel().getColumn(column).setCellRenderer(cellRenderer);
        }
        ordersTable.getColumnModel().getColumn(0).setPreferredWidth(82);
        ordersTable.getColumnModel().getColumn(1).setPreferredWidth(230);
        ordersTable.getColumnModel().getColumn(2).setPreferredWidth(145);
        ordersTable.getColumnModel().getColumn(2).setCellRenderer(new StatusCellRenderer());
        ordersTable.getSelectionModel().addListSelectionListener(this::orderSelectionChanged);
    }

    private JPanel createDetailsCard() {
        JPanel card = createCard();
        card.setLayout(new BorderLayout(0, 12));
        card.setBorder(cardBorder(15, 17, 14, 17));

        JPanel heading = new JPanel();
        heading.setOpaque(false);
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        JLabel eyebrow = new JLabel("SELECTED ORDER");
        eyebrow.setFont(AppTheme.font(10, Font.BOLD));
        eyebrow.setForeground(AppTheme.BLUE);
        JLabel title = new JLabel("Processing details");
        title.setFont(AppTheme.font(17, Font.BOLD));
        title.setForeground(AppTheme.TEXT);
        JLabel description = new JLabel("Review order information before changing its status.");
        description.setFont(AppTheme.font(11, Font.PLAIN));
        description.setForeground(AppTheme.MUTED_TEXT);
        heading.add(eyebrow);
        heading.add(Box.createVerticalStrut(4));
        heading.add(title);
        heading.add(Box.createVerticalStrut(3));
        heading.add(description);

        JPanel details = new JPanel(new GridBagLayout());
        details.setOpaque(false);
        orderIdValue = detailValue("Select an order");
        customerValue = detailValue("—");
        serviceValue = detailValue("—");
        weightValue = detailValue("—");
        addonsValue = detailValue("—");
        amountValue = detailValue("—");
        paymentValue = detailValue("—");
        statusValue = detailValue("—");
        addDetail(details, 0, "Order ID", orderIdValue);
        addDetail(details, 1, "Customer", customerValue);
        addDetail(details, 2, "Service", serviceValue);
        addDetail(details, 3, "Weight", weightValue);
        addDetail(details, 4, "Add-ons", addonsValue);
        addDetail(details, 5, "Order total", amountValue);
        addDetail(details, 6, "Payment", paymentValue);
        addDetail(details, 7, "Current status", statusValue);

        JPanel actions = new JPanel(new BorderLayout(0, 8));
        actions.setOpaque(false);
        JLabel actionHeading = new JLabel("Update status");
        actionHeading.setFont(AppTheme.font(12, Font.BOLD));
        actionHeading.setForeground(AppTheme.TEXT);
        JPanel actionButtons = new JPanel(new GridLayout(2, 2, 8, 8));
        actionButtons.setOpaque(false);

        washingButton = createButton("Mark Washing", ButtonStyle.SECONDARY);
        dryingButton = createButton("Mark Drying", ButtonStyle.SECONDARY);
        readyButton = createButton("Mark Ready", ButtonStyle.PRIMARY);
        claimedButton = createButton("Mark Claimed", ButtonStyle.SECONDARY);
        washingButton.addActionListener(this::washingActionPerformed);
        dryingButton.addActionListener(this::dryingActionPerformed);
        readyButton.addActionListener(this::readyActionPerformed);
        claimedButton.addActionListener(this::claimedActionPerformed);
        setActionButtonsEnabled(false);
        actionButtons.add(washingButton);
        actionButtons.add(dryingButton);
        actionButtons.add(readyButton);
        actionButtons.add(claimedButton);
        actions.add(actionHeading, BorderLayout.NORTH);
        actions.add(actionButtons, BorderLayout.CENTER);

        feedbackLabel = new JLabel("Choose an active order to enable processing actions.");
        feedbackLabel.setFont(AppTheme.font(11, Font.PLAIN));
        feedbackLabel.setForeground(AppTheme.MUTED_TEXT);
        feedbackLabel.setBorder(new EmptyBorder(2, 1, 0, 1));

        JPanel body = new JPanel(new BorderLayout(0, 8));
        body.setOpaque(false);
        body.add(details, BorderLayout.CENTER);
        body.add(actions, BorderLayout.SOUTH);

        card.add(heading, BorderLayout.NORTH);
        card.add(body, BorderLayout.CENTER);
        card.add(feedbackLabel, BorderLayout.SOUTH);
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
        labelConstraints.insets = new Insets(row == 0 ? 4 : 12, 0, 0, 12);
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
        valueConstraints.insets = new Insets(row == 0 ? 4 : 12, 0, 0, 0);
        panel.add(value, valueConstraints);
    }

    private void loadOrders() {
        if (!AuthorizationService.requirePermission(session, Permission.ORDER_VIEW, this)) {
            return;
        }
        try (Connection connection = DBconnection.getConnection()) {
            if (connection == null) {
                tableModel.setRowCount(0);
                updateTableState();
                setFeedback("Database connection unavailable. Active orders could not be loaded.", true);
                return;
            }
            tableModel.setRowCount(0);
            String sql = "SELECT id, customer_name, status FROM orders WHERE status != 'Claimed' ORDER BY id DESC";
            try (PreparedStatement statement = connection.prepareStatement(sql);
                 ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    tableModel.addRow(new Object[]{
                        result.getInt("id"),
                        result.getString("customer_name"),
                        result.getString("status")
                    });
                }
            }
            clearOrderDetails();
            updateTableState();
            setFeedback("Processing list is up to date.", false);
        } catch (SQLException exception) {
            tableModel.setRowCount(0);
            clearOrderDetails();
            updateTableState();
            setFeedback("Could not load active orders: " + exception.getMessage(), true);
        }
    }

    private void applySearchFilter() {
        if (sorter == null || searchField == null) {
            return;
        }
        String query = searchField.getText().trim();
        sorter.setRowFilter(query.isEmpty() ? null
                : RowFilter.regexFilter("(?i)" + Pattern.quote(query), 0, 1, 2));
        updateTableState();
    }

    private void updateTableState() {
        if (tableModel == null || ordersTable == null || resultCountLabel == null) {
            return;
        }
        int total = tableModel.getRowCount();
        int shown = ordersTable.getRowCount();
        resultCountLabel.setText(shown == total
                ? total + (total == 1 ? " active order" : " active orders")
                : "Showing " + shown + " of " + total);
        emptyStateLabel.setText(total == 0
                ? "No active orders are waiting for processing."
                : "No active orders match your search.");
        tableCardLayout.show(tableCards, shown == 0 ? "EMPTY" : "TABLE");
    }

    private void orderSelectionChanged(ListSelectionEvent event) {
        if (event.getValueIsAdjusting()) {
            return;
        }
        int viewRow = ordersTable.getSelectedRow();
        if (viewRow < 0) {
            selectedOrderId = -1;
            clearOrderDetails();
            return;
        }
        int modelRow = ordersTable.convertRowIndexToModel(viewRow);
        selectedOrderId = ((Integer) tableModel.getValueAt(modelRow, 0)).intValue();
        loadOrderDetails(selectedOrderId);
    }

    private void loadOrderDetails(int orderId) {
        if (!AuthorizationService.requirePermission(session, Permission.ORDER_VIEW, this)) {
            return;
        }
        String sql = "SELECT * FROM orders WHERE id = ?";
        try (Connection connection = DBconnection.getConnection()) {
            if (connection == null) {
                setFeedback("Database connection unavailable. Order details could not be loaded.", true);
                return;
            }
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setInt(1, orderId);
                try (ResultSet result = statement.executeQuery()) {
                    if (!result.next()) {
                        clearOrderDetails();
                        setFeedback("That order is no longer available. Refresh the list.", true);
                        return;
                    }
                    orderIdValue.setText(String.valueOf(result.getInt("id")));
                    customerValue.setText(valueOrDash(result.getString("customer_name")));
                    serviceValue.setText(valueOrDash(result.getString("service")));
                    weightValue.setText(String.format(java.util.Locale.US, "%.2f kg", result.getDouble("weight")));
                    addonsValue.setText(valueOrDash(result.getString("addons")));
                    amountValue.setText("Php " + String.format(java.util.Locale.US, "%,.2f", result.getDouble("total_amount")));
                    paymentValue.setText(valueOrDash(result.getString("payment_status")));
                    setCurrentStatus(result.getString("status"));
                    setActionButtonsEnabled(true);
                    setFeedback("Order #" + orderId + " selected. Choose its next processing status.", false);
                }
            }
        } catch (SQLException exception) {
            setFeedback("Could not load order details: " + exception.getMessage(), true);
        }
    }

    private String valueOrDash(String value) {
        return value == null || value.trim().isEmpty() ? "—" : value;
    }

    /**
     * The original workflow has no transition sequence restrictions. Each of
     * its four status buttons may set any active order to its chosen status.
     */
    private void updateStatus(String newStatus) {
        if (!AuthorizationService.requirePermission(session, Permission.PROCESSING_OPERATE, this)) {
            return;
        }
        if (selectedOrderId < 0) {
            setFeedback("Select an order before changing its status.", true);
            return;
        }

        String sql = "UPDATE orders SET status = ? WHERE id = ?";
        try (Connection connection = DBconnection.getConnection()) {
            if (connection == null) {
                setFeedback("Database connection unavailable. Status was not changed.", true);
                return;
            }
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setString(1, newStatus);
                statement.setInt(2, selectedOrderId);
                int changed = statement.executeUpdate();
                if (changed == 0) {
                    setFeedback("That order is no longer available. Refresh the list.", true);
                    loadOrders();
                    return;
                }
            }
            int updatedOrderId = selectedOrderId;
            loadOrders();
            if (STATUS_CLAIMED.equals(newStatus)) {
                setFeedback("Order #" + updatedOrderId + " marked as Claimed and removed from active processing.", false);
            } else {
                setFeedback("Order #" + updatedOrderId + " status updated to " + newStatus + ".", false);
            }
        } catch (SQLException exception) {
            setFeedback("Could not update processing status: " + exception.getMessage(), true);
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
        amountValue.setText("—");
        paymentValue.setText("—");
        setCurrentStatus(null);
        setActionButtonsEnabled(false);
    }

    private void setCurrentStatus(String status) {
        if (statusValue == null) {
            return;
        }
        statusValue.setText(valueOrDash(status));
        if (STATUS_READY.equals(status) || STATUS_CLAIMED.equals(status)) {
            statusValue.setForeground(SUCCESS);
        } else if (STATUS_PENDING.equals(status)) {
            statusValue.setForeground(WARNING);
        } else if (STATUS_WASHING.equals(status) || STATUS_DRYING.equals(status)) {
            statusValue.setForeground(AppTheme.BLUE_DARK);
        } else {
            statusValue.setForeground(AppTheme.TEXT);
        }
    }

    private void setActionButtonsEnabled(boolean enabled) {
        if (washingButton == null) {
            return;
        }
        washingButton.setEnabled(enabled);
        dryingButton.setEnabled(enabled);
        readyButton.setEnabled(enabled);
        claimedButton.setEnabled(enabled);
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
        loadOrders();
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

    private void backActionPerformed(ActionEvent event) {
        dashboardActionPerformed(event);
    }

    private void washingActionPerformed(ActionEvent event) {
        updateStatus(STATUS_WASHING);
    }

    private void dryingActionPerformed(ActionEvent event) {
        updateStatus(STATUS_DRYING);
    }

    private void readyActionPerformed(ActionEvent event) {
        updateStatus(STATUS_READY);
    }

    private void claimedActionPerformed(ActionEvent event) {
        updateStatus(STATUS_CLAIMED);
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
            java.util.logging.Logger.getLogger(ProcessForm.class.getName())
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

    private static final class StatusCellRenderer extends JLabel implements javax.swing.table.TableCellRenderer {
        private StatusCellRenderer() {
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
            } else if (STATUS_READY.equals(status)) {
                setBackground(new Color(232, 246, 239));
                setForeground(SUCCESS);
            } else if (STATUS_WASHING.equals(status) || STATUS_DRYING.equals(status)) {
                setBackground(AppTheme.BLUE_LIGHT);
                setForeground(AppTheme.BLUE_DARK);
            } else if (STATUS_PENDING.equals(status)) {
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

