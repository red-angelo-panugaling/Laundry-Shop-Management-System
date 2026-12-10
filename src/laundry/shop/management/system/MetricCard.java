package laundry.shop.management.system;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

/** Reusable summary card for operational totals and report metrics. */
public class MetricCard extends JPanel {

    private final JLabel valueLabel;

    public MetricCard(String title, String description, Color valueColor) {
        super(new BorderLayout(0, 14));
        setOpaque(true);
        setBackground(AppTheme.SURFACE);
        setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(AppTheme.BORDER, 1, true),
                new EmptyBorder(18, 20, 18, 20)));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(AppTheme.font(14, Font.BOLD));
        titleLabel.setForeground(AppTheme.TEXT);

        JLabel descriptionLabel = new JLabel(description);
        descriptionLabel.setFont(AppTheme.font(12, Font.PLAIN));
        descriptionLabel.setForeground(AppTheme.MUTED_TEXT);

        JPanel labelStack = new JPanel(new BorderLayout(0, 5));
        labelStack.setOpaque(false);
        labelStack.add(titleLabel, BorderLayout.NORTH);
        labelStack.add(descriptionLabel, BorderLayout.CENTER);

        valueLabel = new JLabel("—");
        valueLabel.setFont(AppTheme.font(30, Font.BOLD));
        valueLabel.setForeground(valueColor == null ? AppTheme.BLUE : valueColor);

        add(labelStack, BorderLayout.NORTH);
        add(valueLabel, BorderLayout.CENTER);
    }

    public void setValue(String value) {
        valueLabel.setText(value == null ? "—" : value);
    }

    public String getValue() {
        return valueLabel.getText();
    }
}
