package View.Workout_History_Views;

import javax.swing.*;
import java.awt.*;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import interface_adapter.MasterViewManager;
import use_case.workout_history.ExerciseEntry;

/** Shared presentation helpers for the three read-only history pages. */
final class HistoryViewSupport {
    static final Color ACCENT = new Color(252, 82, 0);
    static final Color PAGE = new Color(248, 248, 248);
    static final Color INK = new Color(35, 35, 35);
    static final Color MUTED = new Color(100, 100, 100);
    private static final DateTimeFormatter DATE =
            DateTimeFormatter.ofPattern("MMM d, uuuu 'at' h:mm a", Locale.ENGLISH);

    private HistoryViewSupport() { }

    static JPanel page() {
        JPanel panel = new JPanel(new BorderLayout(0, 18));
        panel.setBackground(PAGE);
        panel.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        return panel;
    }

    static JLabel heading(String text) {
        JLabel label = new JLabel(text);
        label.putClientProperty("html.disable", Boolean.TRUE);
        label.setForeground(INK);
        label.setFont(label.getFont().deriveFont(Font.BOLD, 28f));
        return label;
    }

    static JLabel secondary(String text) {
        JLabel label = new JLabel(text);
        label.putClientProperty("html.disable", Boolean.TRUE);
        label.setForeground(MUTED);
        return label;
    }

    static JPanel header(JLabel heading, JLabel subtitle, MasterViewManager manager, String backDestination) {
        JPanel header = new JPanel(new BorderLayout(0, 10));
        header.setOpaque(false);
        JButton back = new JButton("\u2190 Back");
        back.setForeground(ACCENT);
        back.setContentAreaFilled(false);
        back.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        back.addActionListener(event -> navigate(manager, backDestination));
        JPanel navigation = new JPanel(new BorderLayout());
        navigation.setOpaque(false);
        navigation.add(back, BorderLayout.WEST);
        header.add(navigation, BorderLayout.NORTH);
        JPanel titles = new JPanel(new BorderLayout(0, 5));
        titles.setOpaque(false);
        titles.add(heading, BorderLayout.NORTH);
        titles.add(subtitle, BorderLayout.CENTER);
        header.add(titles, BorderLayout.CENTER);
        return header;
    }

    static void navigate(MasterViewManager manager, String destination) {
        manager.setState(destination);
        manager.notifyViewChanged();
    }

    static JPanel listPanel() { return new ScrollableList(); }

    static JScrollPane scroll(JPanel list) {
        JScrollPane scroll = new JScrollPane(list);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getViewport().setBackground(PAGE);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        return scroll;
    }

    static String date(LocalDateTime date) { return date == null ? "\u2014" : DATE.format(date); }
    static String count(int count) { return count + (count == 1 ? " exercise" : " exercises"); }
    static String number(double value) {
        return Double.isFinite(value)
                ? new DecimalFormat("0.##", DecimalFormatSymbols.getInstance(Locale.ROOT)).format(value)
                : "\u2014";
    }

    static String escape(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    // ExerciseEntry has no measurement-type metadata. Do not guess units.
    static String repsOrDistance(ExerciseEntry exercise) {
        if (exercise.getName().toLowerCase(Locale.ROOT).contains("run")) {
            double convertedDistance = exercise.getRepsOrDistance()/1000;
            return number(convertedDistance) + " km";
        }
        return number(exercise.getRepsOrDistance()); }
    static String weightOrTime(ExerciseEntry exercise) {
        if (exercise.getName().toLowerCase(Locale.ROOT).contains("run")) {
            double rawTime = exercise.getWeightOrTime();
            return convertSecondsToTime(rawTime);
        }
        return number(exercise.getWeightOrTime()) + " kg"; }


    private static String convertSecondsToTime(double rawTime) {
        long totalSeconds = Math.round(rawTime);

        long hours = totalSeconds / 3600;
        long minutes = (totalSeconds % 3600) / 60;
        long seconds = totalSeconds % 60;

        return String.format(Locale.ROOT, "%d:%02d:%02d",
                hours, minutes, seconds);
    }

    static JButton card(String title, String... details) {
        StringBuilder html = new StringBuilder("<html><b>").append(escape(title)).append("</b>");
        for (String detail : details) {
            html.append("<br><span style='color:#666666'>").append(escape(detail)).append("</span>");
        }
        html.append("</html>");
        JButton card = new JButton(html.toString()) {
            @Override protected void paintComponent(Graphics graphics) {
                Graphics2D g = (Graphics2D) graphics.create();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g.setColor(getModel().isPressed() ? new Color(255, 225, 208)
                        : getModel().isRollover() ? new Color(255, 241, 233) : Color.WHITE);
                g.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
                g.setColor(isFocusOwner() ? ACCENT : new Color(228, 228, 228));
                g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
                g.dispose();
                super.paintComponent(graphics);
                Graphics2D arrow = (Graphics2D) graphics.create();
                arrow.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                arrow.setColor(new Color(140, 140, 140));
                arrow.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                int x = getWidth() - 20, y = getHeight() / 2;
                arrow.drawLine(x - 3, y - 5, x + 2, y);
                arrow.drawLine(x + 2, y, x - 3, y + 5);
                arrow.dispose();
            }
        };
        card.setOpaque(false);
        card.setContentAreaFilled(false);
        card.setBorderPainted(false);
        card.setRolloverEnabled(true);
        card.setForeground(INK);
        card.setHorizontalAlignment(SwingConstants.LEFT);
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 32));
        int height = Math.max(76, card.getPreferredSize().height);
        card.setPreferredSize(new Dimension(240, height));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, height));
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        card.getAccessibleContext().setAccessibleName(title + ", " + String.join(", ", details));
        return card;
    }

    static void addCard(JPanel panel, JButton card) {
        panel.add(card);
        panel.add(Box.createVerticalStrut(10));
    }

    static void empty(JPanel panel, String message) {
        JLabel label = secondary(message);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(label);
    }

    static JPanel detailCard() {
        JPanel panel = new JPanel() {
            @Override protected void paintComponent(Graphics graphics) {
                super.paintComponent(graphics);
                Graphics2D g = (Graphics2D) graphics.create();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g.setColor(Color.WHITE);
                g.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);
                g.dispose();
            }
        };
        panel.setOpaque(false);
        panel.setLayout(new GridLayout(3, 1, 0, 14));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        return panel;
    }

    static JPanel detailRow(String name, JLabel value) {
        JPanel row = new JPanel(new BorderLayout(0, 4));
        row.setOpaque(false);
        value.setForeground(INK);
        value.setFont(value.getFont().deriveFont(Font.BOLD, 20f));
        row.add(secondary(name), BorderLayout.NORTH);
        row.add(value, BorderLayout.CENTER);
        return row;
    }

    private static final class ScrollableList extends JPanel implements Scrollable {
        ScrollableList() {
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
            setBackground(PAGE);
        }
        public Dimension getPreferredScrollableViewportSize() { return new Dimension(320, 250); }
        public int getScrollableUnitIncrement(Rectangle visible, int orientation, int direction) { return 16; }
        public int getScrollableBlockIncrement(Rectangle visible, int orientation, int direction) {
            return Math.max(16, visible.height - 16);
        }
        public boolean getScrollableTracksViewportWidth() { return true; }
        public boolean getScrollableTracksViewportHeight() { return false; }
    }
}

