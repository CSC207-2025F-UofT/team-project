package View;

import View.Routine_Views.RoutinesAccessView;
import interface_adapter.MasterViewManager;
import interface_adapter.Routines_Access.RoutinesAccessViewModel;
import interface_adapter.Workout.Workout_HomePage.WorkoutHomepageViewModel;
import interface_adapter.Workout_History_Search.WorkoutHistorySearchViewModel;

import javax.swing.*;
import java.awt.*;
import java.util.Objects;

/** Shared bottom navigation design. Create one instance per homepage. */
public final class GlobalNavigationBar extends JPanel {
    public static final String ROUTINES = RoutinesAccessViewModel.VIEW_NAME;
    public static final String WORKOUT = WorkoutHomepageViewModel.VIEW_NAME;
    public static final String HISTORY = WorkoutHistorySearchViewModel.VIEW_NAME;
    private static final Color ACCENT = new Color(252, 82, 0);
    private static final Color INACTIVE = new Color(95, 95, 95);

    public GlobalNavigationBar(MasterViewManager manager, String activeViewName) {
        Objects.requireNonNull(manager);
        setLayout(new GridLayout(1, 3));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(225, 225, 225)));
        addTab(manager, activeViewName, ROUTINES, "Routines", 0);
        addTab(manager, activeViewName, WORKOUT, "Workout", 1);
        addTab(manager, activeViewName, HISTORY, "History", 2);
    }

    private void addTab(MasterViewManager manager, String active, String destination,
                        String label, int symbol) {
        boolean selected = destination.equals(active);
        JButton tab = new JButton(label, new TabIcon(symbol));
        tab.setPreferredSize(new Dimension(100, 66));
        tab.setVerticalTextPosition(SwingConstants.BOTTOM);
        tab.setHorizontalTextPosition(SwingConstants.CENTER);
        tab.setIconTextGap(4);
        tab.setForeground(selected ? ACCENT : INACTIVE);
        tab.setFont(tab.getFont().deriveFont(selected ? Font.BOLD : Font.PLAIN, 12f));
        tab.setContentAreaFilled(false);
        tab.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 3, 0, selected ? ACCENT : Color.WHITE),
                BorderFactory.createEmptyBorder(7, 4, 5, 4)));
        tab.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        tab.getAccessibleContext().setAccessibleDescription(selected ? "Current page" : "Open " + label);
        tab.addActionListener(event -> {
            if (!destination.equals(manager.getCurrentViewName())) {
                manager.setState(destination);
                manager.notifyViewChanged();
            }
        });
        add(tab);
    }

    /** Small line icons painted in the current tab foreground color. */
    private static final class TabIcon implements Icon {
        private final int type;
        TabIcon(int type) { this.type = type; }
        public int getIconWidth() { return 24; }
        public int getIconHeight() { return 24; }
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D p = (Graphics2D) g.create();
            p.translate(x, y);
            p.setColor(c.getForeground());
            p.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            p.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            if (type == 0) {
                p.drawRoundRect(5, 4, 14, 17, 3, 3);
                p.drawRoundRect(9, 2, 6, 5, 2, 2);
                p.drawLine(9, 11, 15, 11); p.drawLine(9, 15, 15, 15);
            } else if (type == 1) {
                p.drawLine(8, 12, 16, 12);
                p.drawRoundRect(4, 6, 4, 12, 2, 2);
                p.drawRoundRect(16, 6, 4, 12, 2, 2);
                p.drawLine(2, 9, 2, 15); p.drawLine(22, 9, 22, 15);
            } else {
                // Circular history arrow
                p.drawArc(3, 3, 18, 18, 154, 286);

                // Arrowhead
                p.drawLine(4, 3, 4, 8);
                p.drawLine(4, 8, 9, 8);

                // Clock hands
                p.drawLine(12, 7, 12, 12);
                p.drawLine(12, 12, 16, 14);
            }
            p.dispose();
        }
    }
}
