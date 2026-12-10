package auth;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.event.ActionEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import java.util.Arrays;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.WindowConstants;
import javax.swing.border.EmptyBorder;
import laundry.shop.management.system.AppTheme;
import laundry.shop.management.system.DashboardForm;

public class LoginForm extends javax.swing.JFrame {

    private static final Color SUCCESS = new Color(43, 126, 91);
    private static final Color DANGER = new Color(173, 55, 62);
    private static final Color BRAND_LIGHT = new Color(218, 228, 240);
    private static final Color BRAND_MUTED = new Color(174, 194, 216);

    private final AuthenticationService authenticationService = new AuthenticationService();
    private JTextField unTF;
    private JPasswordField pwTF;
    private JButton loginbtn;
    private JButton showPasswordButton;
    private JLabel signupbtnTF;
    private JLabel feedbackLabel;
    private boolean passwordVisible;

    public LoginForm() {
        buildInterface();
    }

    private void buildInterface() {
        setTitle("Laundry Shop Management System | Login");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1024, 620));
        setPreferredSize(new Dimension(1240, 720));

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(AppTheme.PAGE_BACKGROUND);
        root.add(createBrandPanel(), BorderLayout.WEST);
        root.add(createFormPanel(), BorderLayout.CENTER);
        setContentPane(root);
        pack();
        setLocationRelativeTo(null);
    }

    private JPanel createBrandPanel() {
        BrandPanel brand = new BrandPanel();
        brand.setLayout(new BorderLayout());
        brand.setPreferredSize(new Dimension(420, 0));
        brand.setMinimumSize(new Dimension(360, 0));
        brand.setBorder(new EmptyBorder(52, 46, 44, 46));

        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

        JLabel eyebrow = createLabel("LAUNDRY OPERATIONS", 10, Font.BOLD, BRAND_MUTED);
        eyebrow.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel name = createLabel("Laundry Shop", 34, Font.BOLD, Color.WHITE);
        name.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel system = createLabel("Management System", 22, Font.PLAIN, BRAND_LIGHT);
        system.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel description = createLabel(
                "<html>Track orders, processing, billing,<br>and reports in one workspace.</html>",
                13, Font.PLAIN, BRAND_LIGHT);
        description.setAlignmentX(Component.LEFT_ALIGNMENT);

        content.add(eyebrow);
        content.add(Box.createVerticalStrut(16));
        content.add(name);
        content.add(Box.createVerticalStrut(5));
        content.add(system);
        content.add(Box.createVerticalStrut(28));
        content.add(description);

        JLabel footer = createLabel("SECURE SIGN-IN", 9, Font.BOLD, BRAND_MUTED);
        footer.setHorizontalAlignment(SwingConstants.LEFT);

        brand.add(content, BorderLayout.CENTER);
        brand.add(footer, BorderLayout.SOUTH);
        return brand;
    }

    private JPanel createFormPanel() {
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(AppTheme.PAGE_BACKGROUND);
        formPanel.setBorder(new EmptyBorder(32, 40, 32, 40));

        JPanel card = new JPanel();
        card.setBackground(AppTheme.SURFACE);
        card.setBorder(cardBorder(36, 38, 30, 38));
        card.setPreferredSize(new Dimension(460, 540));
        card.setMaximumSize(new Dimension(460, Integer.MAX_VALUE));
        card.add(createFormContent());
        formPanel.add(card);
        return formPanel;
    }

    private JPanel createFormContent() {
        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel eyebrow = createLabel("SIGN IN", 10, Font.BOLD, AppTheme.BLUE);
        eyebrow.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel title = createLabel("Welcome back", 28, Font.BOLD, AppTheme.TEXT);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel subtitle = createLabel("Sign in to continue to your laundry shop workspace.",
                13, Font.PLAIN, AppTheme.MUTED_TEXT);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        unTF = new JTextField();
        styleField(unTF, 360);
        unTF.addActionListener(event -> loginbtn.doClick());

        pwTF = new JPasswordField();
        pwTF.setEchoChar('*');
        styleField(pwTF, 280);
        pwTF.addActionListener(event -> loginbtn.doClick());

        showPasswordButton = createButton("Show", ButtonStyle.SECONDARY, 70, 42);
        showPasswordButton.addActionListener(event -> togglePasswordVisibility());

        JPanel passwordRow = new JPanel(new BorderLayout(8, 0));
        passwordRow.setOpaque(false);
        passwordRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        passwordRow.setMaximumSize(new Dimension(380, 42));
        passwordRow.add(pwTF, BorderLayout.CENTER);
        passwordRow.add(showPasswordButton, BorderLayout.EAST);

        feedbackLabel = createLabel(" ", 11, Font.PLAIN, AppTheme.MUTED_TEXT);
        feedbackLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        feedbackLabel.setBorder(new EmptyBorder(2, 1, 0, 1));
        feedbackLabel.setMinimumSize(new Dimension(360, 17));

        loginbtn = createButton("Login", ButtonStyle.PRIMARY, 360, 44);
        loginbtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        loginbtn.addActionListener(this::loginbtnActionPerformed);

        JPanel signupRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        signupRow.setOpaque(false);
        signupRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel prompt = createLabel("Need access?", 11, Font.PLAIN, AppTheme.MUTED_TEXT);
        signupbtnTF = createLabel("SignUp?", 11, Font.BOLD, AppTheme.BLUE_DARK);
        signupbtnTF.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        signupbtnTF.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                signupbtnTFMouseClicked(event);
            }
        });
        signupRow.add(prompt);
        signupRow.add(signupbtnTF);

        content.add(eyebrow);
        content.add(Box.createVerticalStrut(8));
        content.add(title);
        content.add(Box.createVerticalStrut(4));
        content.add(subtitle);
        content.add(Box.createVerticalStrut(26));
        content.add(createFieldPanel("Username", unTF));
        content.add(Box.createVerticalStrut(16));
        content.add(createFieldPanel("Password", passwordRow));
        content.add(Box.createVerticalStrut(10));
        content.add(feedbackLabel);
        content.add(Box.createVerticalStrut(14));
        content.add(loginbtn);
        content.add(Box.createVerticalStrut(18));
        content.add(signupRow);
        return content;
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

    private void togglePasswordVisibility() {
        passwordVisible = !passwordVisible;
        pwTF.setEchoChar(passwordVisible ? (char) 0 : '*');
        showPasswordButton.setText(passwordVisible ? "Hide" : "Show");
    }

    private void signupbtnTFMouseClicked(java.awt.event.MouseEvent evt) {
        javax.swing.JOptionPane.showMessageDialog(this,
                "Public registration is available. Submitted accounts require administrator approval.",
                "Account Registration",
                javax.swing.JOptionPane.INFORMATION_MESSAGE);
    }

    private void loginbtnActionPerformed(ActionEvent evt) {
        String username = unTF.getText().trim();
        char[] password = pwTF.getPassword();

        if (username.isEmpty() || new String(password).trim().isEmpty()) {
            setFeedback("Please fill in all fields!", FeedbackState.ERROR);
            Arrays.fill(password, '\0');
            return;
        }

        setFeedback("Signing in...", FeedbackState.INFO);
        loginbtn.setEnabled(false);
        try {
            UserSession session = authenticationService.authenticate(username, password);
            if (session != null) {
                setFeedback("Login successful. Opening dashboard...", FeedbackState.SUCCESS);
                DashboardForm dashboard = new DashboardForm(session);
                dashboard.setVisible(true);
                dispose();
            } else {
                setFeedback("Invalid username or password!", FeedbackState.ERROR);
            }
        } catch (AuthenticationService.RbacSchemaNotReadyException exception) {
            setFeedback("RBAC setup required: " + exception.getMessage(), FeedbackState.ERROR);
        } catch (AccountStatusException exception) {
            setFeedback(exception.getMessage(), FeedbackState.ERROR);
        } catch (SQLException exception) {
            setFeedback("Authentication failed: " + exception.getMessage(), FeedbackState.ERROR);
        } catch (Exception exception) {
            setFeedback("Unable to sign in: " + exception.getMessage(), FeedbackState.ERROR);
        } finally {
            Arrays.fill(password, '\0');
            loginbtn.setEnabled(true);
        }
    }

    private void setFeedback(String message, FeedbackState state) {
        if (feedbackLabel == null) {
            return;
        }
        feedbackLabel.setText(message);
        if (state == FeedbackState.ERROR) {
            feedbackLabel.setForeground(DANGER);
        } else if (state == FeedbackState.SUCCESS) {
            feedbackLabel.setForeground(SUCCESS);
        } else {
            feedbackLabel.setForeground(AppTheme.MUTED_TEXT);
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
            java.util.logging.Logger.getLogger(LoginForm.class.getName())
                    .log(java.util.logging.Level.SEVERE, null, exception);
        }

        java.awt.EventQueue.invokeLater(new Runnable() {
            @Override
            public void run() {
                new LoginForm().setVisible(true);
            }
        });
    }

    private enum ButtonStyle { PRIMARY, SECONDARY }

    private enum FeedbackState { INFO, SUCCESS, ERROR }

    private static final class BrandPanel extends JPanel {
        private BrandPanel() {
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D painter = (Graphics2D) graphics.create();
            painter.setPaint(new GradientPaint(
                    0, 0, AppTheme.NAVY, getWidth(), getHeight(), AppTheme.BLUE_DARK));
            painter.fillRect(0, 0, getWidth(), getHeight());
            painter.setColor(new Color(255, 255, 255, 18));
            painter.fillOval(getWidth() - 150, -70, 280, 280);
            painter.dispose();
        }
    }
}
