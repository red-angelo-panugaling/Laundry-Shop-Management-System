package laundry.shop.management.system;

import auth.LoginForm;
import auth.AuthorizationService;
import auth.Permission;
import auth.SessionGuard;
import auth.UserSession;
import database.DBconnection;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.UIManager;
import javax.swing.WindowConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.JOptionPane;

/**
 * Main dashboard for the Laundry Shop Management System.
 *
 * The interface is constructed in Java so its layout and styling are easy to
 * maintain alongside the rest of this NetBeans Ant project.
 *
 * @author Red
 */
public class DashboardForm extends javax.swing.JFrame {

    private MetricCard tc;
    private MetricCard po;
    private MetricCard wash;
    private MetricCard dry;
    private MetricCard rfp;
    private MetricCard claimed;
    private MetricCard dincome;
    private UserSession session;

    public DashboardForm() {
        this(null);
    }

    public DashboardForm(UserSession session) {
        this.session = session;
        if (!SessionGuard.requireValidSession(session, this)) {
            return;
        }
        initComponents();
        loadDashboardData();
    }

    public UserSession getSession() {
        return session;
    }

    private void loadDashboardData() {
        if (!AuthorizationService.requirePermission(session, Permission.DASHBOARD_OPERATIONAL_METRICS, this)) return;
        try {
            Connection conn = DBconnection.getConnection();
            if (conn == null) return;

            // Total Customers
            PreparedStatement pst = conn.prepareStatement("SELECT COUNT(*) FROM customers");
            ResultSet rs = pst.executeQuery();
            if (rs.next()) tc.setValue(String.valueOf(rs.getInt(1)));

            // Pending Orders
            pst = conn.prepareStatement("SELECT COUNT(*) FROM orders WHERE status = 'Pending'");
            rs = pst.executeQuery();
            if (rs.next()) po.setValue(String.valueOf(rs.getInt(1)));

            // Washing
            pst = conn.prepareStatement("SELECT COUNT(*) FROM orders WHERE status = 'Washing'");
            rs = pst.executeQuery();
            if (rs.next()) wash.setValue(String.valueOf(rs.getInt(1)));

            // Drying
            pst = conn.prepareStatement("SELECT COUNT(*) FROM orders WHERE status = 'Drying'");
            rs = pst.executeQuery();
            if (rs.next()) dry.setValue(String.valueOf(rs.getInt(1)));

            // Ready for Pickup
            pst = conn.prepareStatement("SELECT COUNT(*) FROM orders WHERE status = 'Ready'");
            rs = pst.executeQuery();
            if (rs.next()) rfp.setValue(String.valueOf(rs.getInt(1)));

            // Claimed
            pst = conn.prepareStatement("SELECT COUNT(*) FROM orders WHERE status = 'Claimed'");
            rs = pst.executeQuery();
            if (rs.next()) claimed.setValue(String.valueOf(rs.getInt(1)));

            // Daily Income is queried and displayed only for Admin sessions.
            if (AuthorizationService.isAllowed(session, Permission.DASHBOARD_FINANCIAL_METRICS)) {
                pst = conn.prepareStatement("SELECT COALESCE(SUM(total_amount), 0) FROM orders WHERE payment_status = 'Paid' AND DATE(created_at) = CURDATE()");
                rs = pst.executeQuery();
                if (rs.next()) dincome.setValue("Php " + rs.getDouble(1));
            }

            rs.close();
            pst.close();
            conn.close();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading dashboard: " + e.getMessage());
        }
    }

    private void initComponents() {
        setTitle("Laundry Shop Management System | Dashboard");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1024, 620));
        setPreferredSize(new Dimension(1240, 720));

        tc = new MetricCard("Total customers", "Customer records", AppTheme.BLUE);
        po = new MetricCard("Pending orders", "Waiting to be processed", AppTheme.BLUE);
        wash = new MetricCard("Washing", "Currently being washed", AppTheme.BLUE);
        dry = new MetricCard("Drying", "Currently being dried", AppTheme.BLUE);
        rfp = new MetricCard("Ready for pickup", "Finished orders", AppTheme.BLUE);
        claimed = new MetricCard("Claimed", "Orders picked up", AppTheme.BLUE);
        if (AuthorizationService.isAllowed(session, Permission.DASHBOARD_FINANCIAL_METRICS)) {
            dincome = new MetricCard("Daily income", "Paid orders today", AppTheme.BLUE_DARK);
        }

        SidebarPanel sidebar = new SidebarPanel(
                session,
                "Dashboard",
                this::dashboardActionPerformed,
                this::cbActionPerformed,
                this::obActionPerformed,
                this::pbActionPerformed,
                this::bbActionPerformed,
                this::rbActionPerformed,
                this::staffAccountsActionPerformed,
                this::logoutActionPerformed);

        JPanel content = createDashboardContent();
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(AppTheme.PAGE_BACKGROUND);
        root.add(sidebar, BorderLayout.WEST);
        root.add(content, BorderLayout.CENTER);
        setContentPane(root);

        pack();
        setLocationRelativeTo(null);
    }

    private JPanel createDashboardContent() {
        JPanel content = new JPanel(new BorderLayout(0, 22));
        content.setBackground(AppTheme.PAGE_BACKGROUND);
        content.setBorder(new EmptyBorder(30, 34, 26, 34));

        JPanel heading = new JPanel(new BorderLayout(0, 5));
        heading.setOpaque(false);

        JLabel eyebrow = new JLabel("OVERVIEW");
        eyebrow.setFont(AppTheme.font(11, Font.BOLD));
        eyebrow.setForeground(AppTheme.BLUE);

        JLabel title = new JLabel("Dashboard");
        title.setFont(AppTheme.font(28, Font.BOLD));
        title.setForeground(AppTheme.TEXT);

        String subtitleText = AuthorizationService.isAllowed(session, Permission.DASHBOARD_FINANCIAL_METRICS)
                ? "Monitor today's customers, orders, and income."
                : "Monitor today's customers and orders.";
        JLabel subtitle = new JLabel(subtitleText);
        subtitle.setFont(AppTheme.font(13, Font.PLAIN));
        subtitle.setForeground(AppTheme.MUTED_TEXT);

        JPanel titleStack = new JPanel(new BorderLayout(0, 4));
        titleStack.setOpaque(false);
        titleStack.add(title, BorderLayout.NORTH);
        titleStack.add(subtitle, BorderLayout.CENTER);

        heading.add(eyebrow, BorderLayout.NORTH);
        heading.add(titleStack, BorderLayout.CENTER);

        JPanel cards = new JPanel(new GridLayout(0, 3, 18, 18));
        cards.setBackground(AppTheme.PAGE_BACKGROUND);
        cards.setBorder(new EmptyBorder(2, 1, 8, 8));
        cards.add(tc);
        cards.add(po);
        cards.add(wash);
        cards.add(dry);
        cards.add(rfp);
        cards.add(claimed);
        if (dincome != null) {
            cards.add(dincome);
        }

        JScrollPane cardScroll = new JScrollPane(
                cards,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        cardScroll.setBorder(BorderFactory.createEmptyBorder());
        cardScroll.setOpaque(false);
        cardScroll.getViewport().setBackground(AppTheme.PAGE_BACKGROUND);
        cardScroll.getVerticalScrollBar().setUnitIncrement(18);

        content.add(heading, BorderLayout.NORTH);
        content.add(cardScroll, BorderLayout.CENTER);
        return content;
    }

    private void dashboardActionPerformed(ActionEvent evt) {
        loadDashboardData();
    }

    private void cbActionPerformed(java.awt.event.ActionEvent evt) {
        CustomerForm next = new CustomerForm(session);
        next.setVisible(true);
        this.dispose();
    }

    private void obActionPerformed(java.awt.event.ActionEvent evt) {
        OrderForm next = new OrderForm(session);
        next.setVisible(true);
        this.dispose();
    }

    private void pbActionPerformed(java.awt.event.ActionEvent evt) {
        ProcessForm next = new ProcessForm(session);
        next.setVisible(true);
        this.dispose();
    }

    private void bbActionPerformed(java.awt.event.ActionEvent evt) {
        BillingForm next = new BillingForm(session);
        next.setVisible(true);
        this.dispose();
    }

    private void rbActionPerformed(java.awt.event.ActionEvent evt) {
        if (!AuthorizationService.requirePermission(session, Permission.REPORTS_VIEW, this)) return;
        ReportsForm next = new ReportsForm(session);
        next.setVisible(true);
        this.dispose();
    }

    private void staffAccountsActionPerformed(java.awt.event.ActionEvent evt) {
        if (!AuthorizationService.requirePermission(session, Permission.USER_MANAGEMENT, this)) return;
        UserManagementForm next = new UserManagementForm(session);
        next.setVisible(true);
        this.dispose();
    }

    private void logoutActionPerformed(java.awt.event.ActionEvent evt) {
        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to logout?", "Logout", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            if (session != null) {
                session.invalidate();
                session = null;
            }
            LoginForm next = new LoginForm();
            next.setVisible(true);
            this.dispose();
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
        } catch (ClassNotFoundException | InstantiationException | IllegalAccessException | javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(DashboardForm.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }

        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new LoginForm().setVisible(true);
            }
        });
    }
}
