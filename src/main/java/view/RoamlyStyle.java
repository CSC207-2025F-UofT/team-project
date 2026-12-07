package view;

import javax.swing.*;
import java.awt.*;

/** Shared colors and layout details for the main window. */
public final class RoamlyStyle {
    static final Color BACKGROUND = new Color(248, 249, 253);
    static final Color ACCENT = new Color(105, 91, 190);
    static final Color INK = new Color(36, 42, 58);
    static final Color MUTED = new Color(92, 99, 118);
    static final Color SUCCESS = new Color(35, 125, 80);
    private static final Color OUTLINE = new Color(225, 228, 238);

    private RoamlyStyle() {
    }

    static JLabel heading(String text, float size) {
        JLabel label = new JLabel(text);
        label.setFont(label.getFont().deriveFont(Font.BOLD, size));
        label.setForeground(INK);
        return label;
    }

    static JPanel surface(LayoutManager layout, int padding) {
        JPanel panel = new JPanel(layout);
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(OUTLINE),
                BorderFactory.createEmptyBorder(padding, padding, padding, padding)));
        return panel;
    }

    static void primary(JButton button) {
        // Use a consistent appearance on macOS and Windows.
        button.setUI(new javax.swing.plaf.basic.BasicButtonUI());

        button.setBackground(ACCENT);
        button.setForeground(Color.WHITE);

        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorderPainted(false);
        button.setFocusPainted(false);

        button.setFont(
            button.getFont().deriveFont(Font.BOLD, 14f)
        );

        button.setBorder(
            BorderFactory.createEmptyBorder(11, 20, 11, 20)
        );
        button.setCursor(
            Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );
    }

    static void alignForm(JPanel form) {
        for (Component component : form.getComponents()) {
            if (component instanceof JComponent) {
                ((JComponent) component).setAlignmentX(Component.LEFT_ALIGNMENT);
            }
        }
    }

    static JPanel header(JComponent action, boolean actionOnLeft) {
        JPanel header = new JPanel(new BorderLayout(16, 0));
        header.setBackground(Color.WHITE);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, OUTLINE),
                BorderFactory.createEmptyBorder(12, 24, 12, 24)));
        JLabel brand = heading("Roamly", 20);
        brand.setForeground(ACCENT);
        header.add(action, actionOnLeft ? BorderLayout.WEST : BorderLayout.EAST);
        header.add(brand, actionOnLeft ? BorderLayout.EAST : BorderLayout.WEST);
        return header;
    }

    public static JPanel page(JComponent content, String backLabel, Runnable goBack) {
        JButton back = new JButton(backLabel);
        back.addActionListener(event -> goBack.run());
        JPanel page = new JPanel(new BorderLayout());
        page.add(header(back, true), BorderLayout.NORTH);
        page.add(content, BorderLayout.CENTER);
        return page;
    }
}
