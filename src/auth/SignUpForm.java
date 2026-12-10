package auth;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.event.ActionEvent;
import java.awt.event.MouseEvent;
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
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.WindowConstants;
import javax.swing.border.EmptyBorder;
import laundry.shop.management.system.AppTheme;

public class SignUpForm extends javax.swing.JFrame {

    private static final Color DANGER = new Color(173, 55, 62);
    private static final Color SUCCESS = new Color(43, 126, 91);
    private static final Color BRAND_LIGHT = new Color(218, 228, 240);
    private static final Color BRAND_MUTED = new Color(174, 194, 216);

    private JTextField cunTF;
    private JPasswordField cpw;
    private JPasswordField ccpw;
    private JButton createbtn;
    private JButton back;
    private JLabel feedbackLabel;

    public SignUpForm() {
        buildInterface();
    }

    private void buildInterface() {
        setTitle("Laundry Shop Management System | Create Account");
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

        JLabel eyebrow = createLabel("STAFF ACCESS", 10, Font.BOLD, BRAND_MUTED);
        eyebrow.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel name = createLabel("Laundry Shop", 34, Font.BOLD, Color.WHITE);
        name.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel system = createLabel("Management System", 22, Font.PLAIN, BRAND_LIGHT);
        system.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel description = createLabel(
                "<html>Submit a staff access request.<br>Your account stays pending until an administrator approves it.</html>",
                13, Font.PLAIN, BRAND_LIGHT);
        description.setAlignmentX(Component.LEFT_ALIGNMENT);

        content.add(eyebrow);
        content.add(Box.createVerticalStrut(16));
        content.add(name);
        content.add(Box.createVerticalStrut(5));
        content.add(system);
        content.add(Box.createVerticalStrut(28));
        content.add(description);

        JLabel footer = createLabel("ADMIN APPROVAL REQUIRED", 9, Font.BOLD, BRAND_MUTED);
        footer.setHorizontalAlignment(SwingConstants.LEFT);

        brand.add(content, BorderLayout.CENTER);
        brand.add(footer, BorderLayout.SOUTH);
        return brand;
    }

    private JPanel createFormPanel() {
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(AppTheme.PAGE_BACKGROUND);
        formPanel.setBorder(new EmptyBorder(24, 40, 24, 40));

        JPanel card = new JPanel();
        card.setBackground(AppTheme.SURFACE);
        card.setBorder(cardBorder(34, 40, 32, 40));
        card.setPreferredSize(new Dimension(500, 560));
        card.setMaximumSize(new Dimension(500, Integer.MAX_VALUE));
        card.add(createFormContent());
        formPanel.add(card);
        return formPanel;
    }

    private JPanel createFormContent() {
        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel eyebrow = createLabel("ACCOUNT REQUEST", 10, Font.BOLD, AppTheme.BLUE);
        eyebrow.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel title = createLabel("Create an account", 28, Font.BOLD, AppTheme.TEXT);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel subtitle = createLabel(
                "<html><div style='width:360px;line-height:1.4;'>Staff accounts are reviewed by an administrator. Login access is granted only after approval.</div></html>",
                13, Font.PLAIN, AppTheme.MUTED_TEXT);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        subtitle.setBorder(new EmptyBorder(0, 1, 0, 0));

        cunTF = new JTextField();
        styleField(cunTF, 416);
        cunTF.addActionListener(event -> createbtn.doClick());

        cpw = new JPasswordField();
        cpw.setEchoChar('*');
        styleField(cpw, 336);
        cpw.addActionListener(event -> createbtn.doClick());
        JButton showPasswordButton = createButton("Show", ButtonStyle.SECONDARY, 72, 42);
        showPasswordButton.addActionListener(
                event -> togglePasswordVisibility(cpw, showPasswordButton));

        ccpw = new JPasswordField();
        ccpw.setEchoChar('*');
        styleField(ccpw, 336);
        ccpw.addActionListener(event -> createbtn.doClick());
        JButton showConfirmButton = createButton("Show", ButtonStyle.SECONDARY, 72, 42);
        showConfirmButton.addActionListener(
                event -> togglePasswordVisibility(ccpw, showConfirmButton));

        feedbackLabel = createLabel(
                "<html><div style='width:360px;line-height:1.35;'>Username: 3-50 characters. Password: 8-72 characters with at least one letter and one number.</div></html>",
                11, Font.PLAIN, AppTheme.MUTED_TEXT);
        feedbackLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        feedbackLabel.setBorder(new EmptyBorder(0, 1, 0, 1));

        createbtn = createButton("Submit Registration", ButtonStyle.PRIMARY, 416, 44);
        createbtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        createbtn.addActionListener(this::createbtnActionPerformed);

        back = createButton("Back to Login", ButtonStyle.SECONDARY, 416, 44);
        back.setAlignmentX(Component.LEFT_ALIGNMENT);
        back.addActionListener(this::backActionPerformed);

        content.add(eyebrow);
        content.add(Box.createVerticalStrut(10));
        content.add(title);
        content.add(Box.createVerticalStrut(6));
        content.add(subtitle);
        content.add(Box.createVerticalStrut(22));
        content.add(createFieldPanel("Username", cunTF));
        content.add(Box.createVerticalStrut(16));
        content.add(createFieldPanel("Password", createPasswordRow(cpw, showPasswordButton)));
        content.add(Box.createVerticalStrut(16));
        content.add(createFieldPanel("Confirm Password", createPasswordRow(ccpw, showConfirmButton)));
        content.add(Box.createVerticalStrut(12));
        content.add(feedbackLabel);
        content.add(Box.createVerticalStrut(16));
        content.add(createbtn);
        content.add(Box.createVerticalStrut(10));
        content.add(back);
        return content;
    }

    private JPanel createPasswordRow(JPasswordField field, JButton toggleButton) {
        JPanel row = new JPanel(new BorderLayout(8, 0));
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(416, 42));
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

    private void backActionPerformed(ActionEvent evt) {
        backMouseClicked(null);
    }

    private void backMouseClicked(MouseEvent evt) {
        LoginForm next = new LoginForm();
        next.setVisible(true);
        this.dispose();
    }

    private void createbtnActionPerformed(ActionEvent evt) {
        char[] password = cpw.getPassword();
        char[] confirmation = ccpw.getPassword();
        createbtn.setEnabled(false);
        setFeedback("Submitting registration...", FeedbackState.INFO);
        try {
            AccountValidation.requirePasswordConfirmation(password, confirmation);
            UserManagementService.registerPublicAccount(cunTF.getText(), password);
            setFeedback("<html><div style='width:360px;line-height:1.35;'>Registration submitted. Your account is pending administrator approval.</div></html>",
                    FeedbackState.SUCCESS);
            showRegistrationSubmittedDialog();
            cunTF.setText("");
            cpw.setText("");
            ccpw.setText("");
        } catch (DuplicateUsernameException exception) {
            setFeedback(exception.getMessage(), FeedbackState.ERROR);
        } catch (IllegalArgumentException exception) {
            setFeedback(exception.getMessage(), FeedbackState.ERROR);
        } catch (SQLException exception) {
            setFeedback("Unable to submit registration: " + exception.getMessage(), FeedbackState.ERROR);
        } catch (Exception exception) {
            setFeedback("Unable to submit registration: " + exception.getMessage(), FeedbackState.ERROR);
        } finally {
            Arrays.fill(password, '\0');
            Arrays.fill(confirmation, '\0');
            createbtn.setEnabled(true);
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

    private void showRegistrationSubmittedDialog() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(20, 24, 18, 24));

        JLabel title = createLabel("Registration submitted", 18, Font.BOLD, AppTheme.TEXT);
        JLabel body = createLabel(
                "<html><div style='width:340px;line-height:1.5;'>"
                + "Your account request has been submitted and is pending administrator approval.<br><br>"
                + "You can sign in once an administrator approves your account."
                + "</div></html>",
                12, Font.PLAIN, AppTheme.MUTED_TEXT);
        body.setBorder(new EmptyBorder(0, 1, 0, 0));

        panel.add(title, BorderLayout.NORTH);
        panel.add(body, BorderLayout.CENTER);
        JOptionPane.showMessageDialog(this, panel, "Registration Submitted", JOptionPane.PLAIN_MESSAGE);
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
            java.util.logging.Logger.getLogger(SignUpForm.class.getName())
                    .log(java.util.logging.Level.SEVERE, null, exception);
        }

        java.awt.EventQueue.invokeLater(new Runnable() {
            @Override
            public void run() {
                new SignUpForm().setVisible(true);
            }
        });
    }

    private enum ButtonStyle { PRIMARY, SECONDARY }

    private enum FeedbackState { INFO, ERROR, SUCCESS }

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
