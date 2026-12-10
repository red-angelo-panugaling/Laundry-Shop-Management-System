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
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.RowFilter;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.WindowConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableRowSorter;

public class ReportsForm extends javax.swing.JFrame {

    private static final Color SUCCESS = new Color(43, 126, 91);
    private static final Color WARNING = new Color(166, 111, 31);
    private static final Color DANGER = new Color(173, 55, 62);
    private static final String ALL_STATUSES = "All statuses";
    private static final String ALL_PAYMENTS = "All payment statuses";

    private final UserSession session;
    private DefaultTableModel tableModel;
    private JTable reportTable;
    private TableRowSorter<DefaultTableModel> sorter;
    private CardLayout tableCardLayout;
    private JPanel tableCards;
    private JLabel resultCountLabel;
    private JLabel emptyStateLabel;
    private JLabel loadingStateLabel;
    private JLabel feedbackLabel;
    private JTextField fromDateField;
    private JTextField toDateField;
    private JComboBox<String> statusFilter;
    private JComboBox<String> paymentFilter;
    private MetricCard totalOrdersCard;
    private MetricCard totalIncomeCard;
    private MetricCard totalUnpaidCard;

    public ReportsForm() {
        this(null);
    }

    public ReportsForm(UserSession session) {
        this.session = session;
        if (!SessionGuard.requireValidSession(session, this)) {
            return;
        }
        if (!AuthorizationService.requirePermission(session, Permission.REPORTS_VIEW, this)) {
            dispose();
            new DashboardForm(session).setVisible(true);
            return;
        }

        tableModel = new DefaultTableModel(
                new Object[]{"ID", "CUSTOMER", "SERVICE", "WEIGHT", "TOTAL", "STATUS", "PAYMENT", "DATE"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int column) {
                if (column == 0) {
                    return Integer.class;
                }
                if (column == 3 || column == 4) {
                    return Double.class;
                }
                return String.class;
            }
        };
        reportTable = new JTable(tableModel);
        sorter = new TableRowSorter<DefaultTableModel>(tableModel);
        tableCardLayout = new CardLayout();
        tableCards = new JPanel(tableCardLayout);

        buildInterface();
        refreshReport();
    }

    public UserSession getSession() {
        return session;
    }

    private void buildInterface() {
        setTitle("Laundry Shop Management System | Reports");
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
                session, "Reports",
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

        JLabel eyebrow = new JLabel("REPORTS");
        eyebrow.setFont(AppTheme.font(10, Font.BOLD));
        eyebrow.setForeground(AppTheme.BLUE);
        JLabel title = new JLabel("Reports Management");
        title.setFont(AppTheme.font(26, Font.BOLD));
        title.setForeground(AppTheme.TEXT);
        JLabel subtitle = new JLabel("Review stored order activity and payment totals from billing records.");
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
        JPanel toolbar = new JPanel(new BorderLayout(10, 0));
        toolbar.setOpaque(false);

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 7, 0));
        filters.setOpaque(false);

        fromDateField = new JTextField(10);
        styleTextField(fromDateField, 92);
        fromDateField.setToolTipText("From date, yyyy-MM-dd. Press Enter to apply.");
        toDateField = new JTextField(10);
        styleTextField(toDateField, 92);
        toDateField.setToolTipText("To date, yyyy-MM-dd. Press Enter to apply.");

        statusFilter = new JComboBox<String>(new String[]{
            ALL_STATUSES, "Pending", "Washing", "Drying", "Ready", "Claimed"
        });
        styleComboBox(statusFilter, 124);
        paymentFilter = new JComboBox<String>(new String[]{
            ALL_PAYMENTS, "Paid", "Unpaid"
        });
        styleComboBox(paymentFilter, 132);

        fromDateField.addActionListener(event -> applyFilters());
        toDateField.addActionListener(event -> applyFilters());
        fromDateField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent event) {
                applyFilters();
            }
        });
        toDateField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent event) {
                applyFilters();
            }
        });
        statusFilter.addActionListener(event -> applyFilters());
        paymentFilter.addActionListener(event -> applyFilters());

        filters.add(createToolbarLabel("From"));
        filters.add(fromDateField);
        filters.add(createToolbarLabel("To"));
        filters.add(toDateField);
        filters.add(createToolbarLabel("Status"));
        filters.add(statusFilter);
        filters.add(createToolbarLabel("Payment"));
        filters.add(paymentFilter);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        JButton clear = createButton("Clear", ButtonStyle.SECONDARY);
        clear.addActionListener(event -> clearFilters());
        JButton refresh = createButton("Refresh", ButtonStyle.SECONDARY);
        refresh.addActionListener(this::refreshBtnActionPerformed);
        actions.add(clear);
        actions.add(refresh);

        toolbar.add(filters, BorderLayout.CENTER);
        toolbar.add(actions, BorderLayout.EAST);
        return toolbar;
    }

    private JLabel createToolbarLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(AppTheme.font(10, Font.BOLD));
        label.setForeground(AppTheme.MUTED_TEXT);
        return label;
    }

    private JPanel createWorkspace() {
        JPanel workspace = new JPanel(new BorderLayout(0, 12));
        workspace.setOpaque(false);
        workspace.add(createSummarySection(), BorderLayout.NORTH);
        workspace.add(createTableCard(), BorderLayout.CENTER);
        return workspace;
    }

    private JPanel createSummarySection() {
        JPanel section = new JPanel(new BorderLayout(0, 8));
        section.setOpaque(false);

        JLabel eyebrow = new JLabel("SUMMARY");
        eyebrow.setFont(AppTheme.font(10, Font.BOLD));
        eyebrow.setForeground(AppTheme.BLUE);

        JPanel cards = new JPanel(new GridLayout(1, 3, 14, 0));
        cards.setOpaque(false);
        totalOrdersCard = new MetricCard("Total orders", "All recorded orders", AppTheme.BLUE);
        totalIncomeCard = new MetricCard("Paid income", "Stored orders marked paid", SUCCESS);
        totalUnpaidCard = new MetricCard("Unpaid amount", "Stored orders marked unpaid", WARNING);
        cards.add(totalOrdersCard);
        cards.add(totalIncomeCard);
        cards.add(totalUnpaidCard);

        section.add(eyebrow, BorderLayout.NORTH);
        section.add(cards, BorderLayout.CENTER);
        return section;
    }

    private JPanel createTableCard() {
        JPanel card = createCard();
        card.setLayout(new BorderLayout(0, 10));
        card.setBorder(cardBorder(14, 14, 12, 14));

        JPanel heading = new JPanel(new BorderLayout());
        heading.setOpaque(false);
        JPanel headingStack = new JPanel();
        headingStack.setOpaque(false);
        headingStack.setLayout(new BoxLayout(headingStack, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("Order activity");
        title.setFont(AppTheme.font(15, Font.BOLD));
        title.setForeground(AppTheme.TEXT);
        JLabel subtitle = new JLabel("Stored orders with status, payment, and date details.");
        subtitle.setFont(AppTheme.font(11, Font.PLAIN));
        subtitle.setForeground(AppTheme.MUTED_TEXT);
        headingStack.add(title);
        headingStack.add(Box.createVerticalStrut(3));
        headingStack.add(subtitle);

        resultCountLabel = new JLabel("Loading orders...");
        resultCountLabel.setFont(AppTheme.font(11, Font.PLAIN));
        resultCountLabel.setForeground(AppTheme.MUTED_TEXT);
        resultCountLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        heading.add(headingStack, BorderLayout.WEST);
        heading.add(resultCountLabel, BorderLayout.EAST);

        configureTable();
        JScrollPane scroll = new JScrollPane(reportTable);
        scroll.setBorder(BorderFactory.createLineBorder(AppTheme.BORDER));
        scroll.getViewport().setBackground(Color.WHITE);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        emptyStateLabel = new JLabel("", SwingConstants.CENTER);
        emptyStateLabel.setFont(AppTheme.font(13, Font.PLAIN));
        emptyStateLabel.setForeground(AppTheme.MUTED_TEXT);
        emptyStateLabel.setBorder(new EmptyBorder(24, 16, 24, 16));
        loadingStateLabel = new JLabel("Loading report data...", SwingConstants.CENTER);
        loadingStateLabel.setFont(AppTheme.font(13, Font.PLAIN));
        loadingStateLabel.setForeground(AppTheme.MUTED_TEXT);
        loadingStateLabel.setBorder(new EmptyBorder(24, 16, 24, 16));

        tableCards.setBackground(Color.WHITE);
        tableCards.add(scroll, "TABLE");
        tableCards.add(emptyStateLabel, "EMPTY");
        tableCards.add(loadingStateLabel, "LOADING");

        feedbackLabel = new JLabel(" ");
        feedbackLabel.setFont(AppTheme.font(11, Font.PLAIN));
        feedbackLabel.setForeground(AppTheme.MUTED_TEXT);
        feedbackLabel.setBorder(new EmptyBorder(2, 1, 0, 1));

        card.add(heading, BorderLayout.NORTH);
        card.add(tableCards, BorderLayout.CENTER);
        card.add(feedbackLabel, BorderLayout.SOUTH);
        return card;
    }

    private void configureTable() {
        reportTable.setRowSorter(sorter);
        reportTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        reportTable.setRowHeight(36);
        reportTable.setFont(AppTheme.font(11, Font.PLAIN));
        reportTable.setForeground(AppTheme.TEXT);
        reportTable.setBackground(Color.WHITE);
        reportTable.setSelectionBackground(AppTheme.BLUE_LIGHT);
        reportTable.setSelectionForeground(AppTheme.TEXT);
        reportTable.setGridColor(AppTheme.BORDER);
        reportTable.setShowVerticalLines(false);
        reportTable.setShowHorizontalLines(true);
        reportTable.setFillsViewportHeight(true);
        reportTable.setIntercellSpacing(new Dimension(0, 1));
        reportTable.setAutoCreateRowSorter(false);
        reportTable.getTableHeader().setFont(AppTheme.font(10, Font.BOLD));
        reportTable.getTableHeader().setForeground(AppTheme.MUTED_TEXT);
        reportTable.getTableHeader().setBackground(new Color(248, 250, 252));
        reportTable.getTableHeader().setPreferredSize(new Dimension(0, 38));
        reportTable.getTableHeader().setReorderingAllowed(false);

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
                if (column == 3 && value instanceof Double) {
                    setHorizontalAlignment(SwingConstants.RIGHT);
                    setText(String.format(Locale.US, "%,.2f kg", (Double) value));
                } else if (column == 4 && value instanceof Double) {
                    setHorizontalAlignment(SwingConstants.RIGHT);
                    setText(formatMoney((Double) value));
                } else {
                    setHorizontalAlignment(SwingConstants.LEFT);
                }
                return component;
            }
        };
        for (int column = 0; column < reportTable.getColumnModel().getColumnCount(); column++) {
            reportTable.getColumnModel().getColumn(column).setCellRenderer(normal);
        }
        reportTable.getColumnModel().getColumn(5).setCellRenderer(new BadgeRenderer());
        reportTable.getColumnModel().getColumn(6).setCellRenderer(new BadgeRenderer());
        reportTable.getColumnModel().getColumn(0).setPreferredWidth(70);
        reportTable.getColumnModel().getColumn(1).setPreferredWidth(165);
        reportTable.getColumnModel().getColumn(2).setPreferredWidth(130);
        reportTable.getColumnModel().getColumn(3).setPreferredWidth(100);
        reportTable.getColumnModel().getColumn(4).setPreferredWidth(115);
        reportTable.getColumnModel().getColumn(5).setPreferredWidth(110);
        reportTable.getColumnModel().getColumn(6).setPreferredWidth(110);
        reportTable.getColumnModel().getColumn(7).setPreferredWidth(120);
    }

    private void refreshReport() {
        if (!AuthorizationService.requirePermission(session, Permission.REPORTS_VIEW, this)) {
            return;
        }
        setLoadingState();
        loadReport();
        loadSummary();
    }

    private void loadReport() {
        if (!AuthorizationService.requirePermission(session, Permission.REPORTS_VIEW, this)) {
            return;
        }

        String sql = "SELECT id, customer_name, service, weight, total_amount, status, payment_status, DATE(created_at) as order_date FROM orders ORDER BY id DESC";
        try (Connection connection = DBconnection.getConnection()) {
            if (connection == null) {
                showReportUnavailable("Database connection unavailable. The report was not loaded.");
                return;
            }
            try (PreparedStatement statement = connection.prepareStatement(sql);
                    ResultSet resultSet = statement.executeQuery()) {
                tableModel.setRowCount(0);
                while (resultSet.next()) {
                    tableModel.addRow(new Object[]{
                        resultSet.getInt("id"),
                        resultSet.getString("customer_name"),
                        resultSet.getString("service"),
                        resultSet.getDouble("weight"),
                        resultSet.getDouble("total_amount"),
                        resultSet.getString("status"),
                        resultSet.getString("payment_status"),
                        resultSet.getString("order_date")
                    });
                }
            }
            applyFilters();
        } catch (Exception exception) {
            showReportUnavailable("Could not load report: " + exception.getMessage());
        }
    }

    private void loadSummary() {
        if (!AuthorizationService.requirePermission(session, Permission.REPORTS_VIEW, this)) {
            return;
        }

        resetSummary();
        String countSql = "SELECT COUNT(*) FROM orders";
        String incomeSql = "SELECT COALESCE(SUM(total_amount), 0) FROM orders WHERE payment_status = 'Paid'";
        String unpaidSql = "SELECT COALESCE(SUM(total_amount), 0) FROM orders WHERE payment_status = 'Unpaid'";
        try (Connection connection = DBconnection.getConnection()) {
            if (connection == null) {
                setFeedback("Database connection unavailable. The financial summary was not loaded.", true);
                return;
            }
            try (PreparedStatement statement = connection.prepareStatement(countSql);
                    ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    totalOrdersCard.setValue(String.valueOf(resultSet.getInt(1)));
                }
            }
            try (PreparedStatement statement = connection.prepareStatement(incomeSql);
                    ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    totalIncomeCard.setValue(formatMoney(resultSet.getDouble(1)));
                }
            }
            try (PreparedStatement statement = connection.prepareStatement(unpaidSql);
                    ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    totalUnpaidCard.setValue(formatMoney(resultSet.getDouble(1)));
                }
            }
            setFeedback("Summary loaded from stored payment records.", false);
        } catch (Exception exception) {
            resetSummary();
            setFeedback("Could not load financial summary: " + exception.getMessage(), true);
        }
    }

    private void applyFilters() {
        if (sorter == null) {
            return;
        }

        String fromText = fromDateField == null ? "" : fromDateField.getText().trim();
        String toText = toDateField == null ? "" : toDateField.getText().trim();
        LocalDate fromDate = parseDate(fromText);
        LocalDate toDate = parseDate(toText);
        if ((!fromText.isEmpty() && fromDate == null) || (!toText.isEmpty() && toDate == null)) {
            sorter.setRowFilter(null);
            updateTableState();
            setFeedback("Enter date filters as yyyy-MM-dd.", true);
            return;
        }
        if (fromDate != null && toDate != null && fromDate.isAfter(toDate)) {
            sorter.setRowFilter(null);
            updateTableState();
            setFeedback("The from date must be on or before the to date.", true);
            return;
        }

        final String from = fromDate == null ? "" : fromDate.toString();
        final String to = toDate == null ? "" : toDate.toString();
        final String status = statusFilter == null ? ALL_STATUSES : String.valueOf(statusFilter.getSelectedItem());
        final String payment = paymentFilter == null ? ALL_PAYMENTS : String.valueOf(paymentFilter.getSelectedItem());

        sorter.setRowFilter(new RowFilter<DefaultTableModel, Integer>() {
            @Override
            public boolean include(RowFilter.Entry<? extends DefaultTableModel, ? extends Integer> entry) {
                String date = String.valueOf(entry.getValue(7));
                if (!from.isEmpty() && date.compareTo(from) < 0) {
                    return false;
                }
                if (!to.isEmpty() && date.compareTo(to) > 0) {
                    return false;
                }
                if (!ALL_STATUSES.equals(status)
                        && !status.equalsIgnoreCase(String.valueOf(entry.getValue(5)))) {
                    return false;
                }
                if (!ALL_PAYMENTS.equals(payment)
                        && !payment.equalsIgnoreCase(String.valueOf(entry.getValue(6)))) {
                    return false;
                }
                return true;
            }
        });
        updateTableState();
        setFeedback(" ", false);
    }

    private void clearFilters() {
        fromDateField.setText("");
        toDateField.setText("");
        statusFilter.setSelectedItem(ALL_STATUSES);
        paymentFilter.setSelectedItem(ALL_PAYMENTS);
        applyFilters();
    }

    private LocalDate parseDate(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        try {
            return LocalDate.parse(value.trim(), DateTimeFormatter.ISO_LOCAL_DATE);
        } catch (DateTimeParseException exception) {
            return null;
        }
    }

    private void updateTableState() {
        int total = tableModel == null ? 0 : tableModel.getRowCount();
        int shown = reportTable == null ? 0 : reportTable.getRowCount();
        boolean filtered = sorter != null && sorter.getRowFilter() != null;

        if (resultCountLabel != null) {
            if (filtered) {
                resultCountLabel.setText("Showing " + shown + " of " + total + " orders");
            } else {
                resultCountLabel.setText(total + (total == 1 ? " order" : " orders"));
            }
        }
        if (tableCardLayout == null || tableCards == null) {
            return;
        }
        if (total == 0) {
            emptyStateLabel.setText("No orders yet. Create an order to get started.");
            showCard("EMPTY");
        } else if (shown == 0) {
            emptyStateLabel.setText("No orders match the selected filters.");
            showCard("EMPTY");
        } else {
            showCard("TABLE");
        }
    }

    private void showReportUnavailable(String message) {
        tableModel.setRowCount(0);
        if (resultCountLabel != null) {
            resultCountLabel.setText("Report unavailable");
        }
        if (emptyStateLabel != null) {
            emptyStateLabel.setText("Report data could not be loaded.");
        }
        showCard("EMPTY");
        setFeedback(message, true);
    }

    private void setLoadingState() {
        resetSummary();
        if (resultCountLabel != null) {
            resultCountLabel.setText("Loading orders...");
        }
        if (loadingStateLabel != null) {
            loadingStateLabel.setText("Loading report data...");
        }
        showCard("LOADING");
        setFeedback("Loading report data...", false);
    }

    private void resetSummary() {
        if (totalOrdersCard != null) {
            totalOrdersCard.setValue("—");
        }
        if (totalIncomeCard != null) {
            totalIncomeCard.setValue("—");
        }
        if (totalUnpaidCard != null) {
            totalUnpaidCard.setValue("—");
        }
    }

    private void showCard(String name) {
        if (tableCardLayout != null && tableCards != null) {
            tableCardLayout.show(tableCards, name);
        }
    }

    private void setFeedback(String message, boolean error) {
        if (feedbackLabel == null) {
            return;
        }
        feedbackLabel.setText(message == null || message.trim().isEmpty() ? " " : message);
        feedbackLabel.setForeground(error ? DANGER : AppTheme.MUTED_TEXT);
    }

    private String formatMoney(double amount) {
        return String.format(Locale.US, "Php %,.2f", amount);
    }

    private void styleTextField(JTextField field, int width) {
        field.setFont(AppTheme.font(12, Font.PLAIN));
        field.setForeground(AppTheme.TEXT);
        field.setBackground(Color.WHITE);
        field.setCaretColor(AppTheme.BLUE);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppTheme.BORDER),
                new EmptyBorder(0, 8, 0, 8)));
        field.setPreferredSize(new Dimension(width, 36));
        field.setMinimumSize(new Dimension(width, 36));
    }

    private void styleComboBox(JComboBox<String> combo, int width) {
        combo.setFont(AppTheme.font(12, Font.PLAIN));
        combo.setBackground(Color.WHITE);
        combo.setForeground(AppTheme.TEXT);
        combo.setBorder(BorderFactory.createLineBorder(AppTheme.BORDER));
        combo.setPreferredSize(new Dimension(width, 36));
        combo.setMinimumSize(new Dimension(width, 36));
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
        BillingForm next = new BillingForm(session);
        next.setVisible(true);
        dispose();
    }

    private void reportsActionPerformed(ActionEvent event) {
        refreshReport();
    }

    private void backActionPerformed(ActionEvent event) {
        dashboardActionPerformed(event);
    }

    private void refreshBtnActionPerformed(ActionEvent event) {
        refreshReport();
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
            java.util.logging.Logger.getLogger(ReportsForm.class.getName())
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

    private static final class BadgeRenderer extends JLabel implements TableCellRenderer {
        private BadgeRenderer() {
            setOpaque(true);
            setFont(AppTheme.font(10, Font.BOLD));
            setHorizontalAlignment(SwingConstants.CENTER);
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(AppTheme.BORDER),
                    new EmptyBorder(3, 6, 3, 6)));
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean selected, boolean focused, int row, int column) {
            String text = value == null ? "" : value.toString();
            setText(text);
            if (selected) {
                setBackground(AppTheme.BLUE_LIGHT);
                setForeground(AppTheme.TEXT);
            } else if ("Paid".equalsIgnoreCase(text)
                    || "Ready".equalsIgnoreCase(text)
                    || "Claimed".equalsIgnoreCase(text)) {
                setBackground(new Color(232, 246, 239));
                setForeground(SUCCESS);
            } else if ("Pending".equalsIgnoreCase(text)
                    || "Unpaid".equalsIgnoreCase(text)) {
                setBackground(new Color(253, 246, 231));
                setForeground(WARNING);
            } else if ("Washing".equalsIgnoreCase(text)
                    || "Drying".equalsIgnoreCase(text)) {
                setBackground(AppTheme.BLUE_LIGHT);
                setForeground(AppTheme.BLUE_DARK);
            } else {
                setBackground(Color.WHITE);
                setForeground(AppTheme.MUTED_TEXT);
            }
            return this;
        }
    }
}
