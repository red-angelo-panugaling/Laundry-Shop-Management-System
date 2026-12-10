package laundry.shop.management.system;

import java.awt.Color;
import java.awt.Font;

/** Shared colors and typography for the operational screens. */
public final class AppTheme {

    public static final Color NAVY = new Color(23, 49, 79);
    public static final Color BLUE_DARK = new Color(34, 76, 128);
    public static final Color BLUE = new Color(47, 111, 190);
    public static final Color BLUE_LIGHT = new Color(231, 241, 252);
    public static final Color PAGE_BACKGROUND = new Color(245, 247, 250);
    public static final Color SURFACE = Color.WHITE;
    public static final Color TEXT = new Color(34, 47, 62);
    public static final Color MUTED_TEXT = new Color(111, 125, 141);
    public static final Color BORDER = new Color(224, 230, 237);

    private AppTheme() {
    }

    public static Font font(int size, int style) {
        return new Font("Segoe UI", style, size);
    }
}
