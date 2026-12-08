package view;

import javax.swing.JTabbedPane;
import javax.swing.plaf.basic.BasicTabbedPaneUI;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Insets;
import java.awt.Rectangle;

/**
 * Tabs drawn in Roamly's style: rounded purple pills with no borders or focus outline.
 * Used for the My Trips screen's "Manage Trips" and "History & Memories" tabs.
 */
public class RoamlyTabbedPane extends JTabbedPane {

    private static final Color SELECTED = new Color(105, 91, 190);
    private static final Color UNSELECTED = new Color(236, 232, 250);

    public RoamlyTabbedPane() {
        setFont(new Font("SansSerif", Font.BOLD, 16));
        setFocusable(false);
        setOpaque(false);
        setBackground(RoamlyStyle.BACKGROUND);
        setUI(new PillTabUI());
    }

    private static class PillTabUI extends BasicTabbedPaneUI {

        @Override
        protected void installDefaults() {
            super.installDefaults();
            tabInsets = new Insets(8, 22, 8, 22);
            selectedTabPadInsets = new Insets(0, 0, 0, 0);
            tabAreaInsets = new Insets(10, 18, 0, 18);
            contentBorderInsets = new Insets(0, 0, 0, 0);
        }

        @Override
        protected void paintTabBackground(
                Graphics g, int placement, int index,
                int x, int y, int w, int h, boolean selected) {
            g.setColor(selected ? SELECTED : UNSELECTED);
            g.fillRoundRect(x + 2, y + 4, w - 4, h - 6, 14, 14);
        }

        @Override
        protected void paintText(
                Graphics g, int placement, Font font, FontMetrics metrics,
                int index, String title, Rectangle textRect, boolean selected) {
            g.setFont(font);
            g.setColor(selected ? Color.WHITE : SELECTED);
            g.drawString(title, textRect.x, textRect.y + metrics.getAscent());
        }

        @Override
        protected void paintFocusIndicator(
                Graphics g, int placement, Rectangle[] rects, int index,
                Rectangle iconRect, Rectangle textRect, boolean selected) {
            // No focus outline.
        }

        @Override
        protected void paintContentBorder(
                Graphics g, int placement, int selectedIndex) {
            // No default border.
        }
    }
}
