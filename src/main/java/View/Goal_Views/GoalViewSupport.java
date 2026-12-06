package View.Goal_Views;

import entity.GoalType;
import interface_adapter.MasterViewManager;
import interface_adapter.Workout.Workout_HomePage.WorkoutHomepageViewModel;
import use_case.goal.GoalData;
import javax.swing.*;
import java.awt.*;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

/** Shared presentation helpers; no persistence or business operations. */
final class GoalViewSupport {
    static final Color ACCENT = new Color(252, 82, 0);
    static final Color PAGE = new Color(248, 248, 248);
    static final Color INK = new Color(35, 35, 35);
    static final double KG_PER_LB = 0.45359237;
    static final double METRES_PER_MILE = 1609.344;
    // The last supplied GoalData still exposes the legacy running fields.
    // This UI assumes the NEW controller contract (metres and seconds), even
    // though the last supplied DTO getters still use the old names.
    // Set true if your existing records still contain time and pace instead.
    // If the DTO getters are renamed too, update firstTarget/secondTarget below.
    private static final boolean LEGACY_RUNNING_TARGETS = false;
    private GoalViewSupport() {}

    static double firstTarget(GoalData goal) { return goal.getTargetRepsOrTime(); }
    static double secondTarget(GoalData goal) { return goal.getTargetWeightOrPace(); }
    static boolean strength(GoalData goal) { return goal.getType() == GoalType.STRENGTH; }
    static String type(GoalData goal) {
        return goal.getType() == null ? "Unknown" : strength(goal) ? "Strength" : "Running";
    }
    static String firstLabel(GoalData goal) {
        return strength(goal) ? "Reps" : LEGACY_RUNNING_TARGETS ? "Time" : "Distance";
    }
    static String secondLabel(GoalData goal) {
        return strength(goal) ? "Weight" : LEGACY_RUNNING_TARGETS ? "Pace" : "Time";
    }
    static String firstValue(GoalData goal) {
        double value = firstTarget(goal);
        if (strength(goal) || LEGACY_RUNNING_TARGETS) return number(value);
        return number(value / 1000.0) + " km";
    }
    static String secondValue(GoalData goal) {
        double value = secondTarget(goal);
        if (strength(goal)) return number(value) + " kg";
        if (LEGACY_RUNNING_TARGETS) return number(value);
        return duration(value);
    }
    static String number(double value) {
        return new DecimalFormat("0.######", DecimalFormatSymbols.getInstance(Locale.ROOT)).format(value);
    }
    static String duration(double value) {
        if (!Double.isFinite(value) || value < 0) return "—";
        long s = Math.round(value);
        return String.format(Locale.ROOT, "%d:%02d:%02d", s / 3600, (s / 60) % 60, s % 60);
    }
    static String name(GoalData goal) { return goal.getExerciseName() == null ? "" : goal.getExerciseName(); }
    static String html(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
    static void home(MasterViewManager manager) {
        manager.setState(WorkoutHomepageViewModel.VIEW_NAME);
        manager.notifyViewChanged();
    }
    static JButton link(String text) {
        JButton b = new JButton(text);
        b.setForeground(ACCENT); b.setContentAreaFilled(false);
        b.setBorder(BorderFactory.createEmptyBorder(8, 4, 8, 4));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }
    static JButton primary(String text) {
        JButton b = new JButton(text);
        b.setBackground(ACCENT); b.setForeground(Color.WHITE);
        b.setFont(b.getFont().deriveFont(Font.BOLD, 15f));
        b.setPreferredSize(new Dimension(200, 48));
        b.putClientProperty("JButton.buttonType", "roundRect");
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }
    static JPanel page() {
        JPanel p = new JPanel(new BorderLayout(0, 20));
        p.setBackground(PAGE); p.setBorder(BorderFactory.createEmptyBorder(24,24,24,24));
        return p;
    }
    static JPanel header(JLabel heading, JButton back, JButton right) {
        JPanel p = new JPanel(new BorderLayout(0, 10)); p.setOpaque(false);
        JPanel nav = new JPanel(new BorderLayout()); nav.setOpaque(false);
        nav.add(back, BorderLayout.WEST);
        if (right != null) nav.add(right, BorderLayout.EAST);
        p.add(nav, BorderLayout.NORTH);
        heading.setFont(heading.getFont().deriveFont(Font.BOLD,28f)); heading.setForeground(INK);
        p.add(heading, BorderLayout.CENTER); return p;
    }
    static JPanel roundedPanel(Color color) {
        JPanel p = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D c = (Graphics2D) g.create();
                try { c.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    c.setColor(getBackground()); c.fillRoundRect(0,0,getWidth(),getHeight(),22,22);
                } finally { c.dispose(); }
                super.paintComponent(g);
            }
        }; p.setOpaque(false); p.setBackground(color); return p;
    }
    static JPanel detailCard(JLabel... labels) {
        JPanel p = roundedPanel(Color.WHITE); p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(BorderFactory.createEmptyBorder(20,20,20,20));
        for (JLabel l : labels) { l.setAlignmentX(Component.LEFT_ALIGNMENT); p.add(l); p.add(Box.createVerticalStrut(10)); }
        return p;
    }
    static void fill(GoalData goal, JLabel name, JLabel type, JLabel first, JLabel second) {
        name.setText(goal == null ? "No goal selected" : name(goal));
        if (type != null) type.setText(goal == null ? "" : "Type: " + type(goal));
        first.setText(goal == null ? "" : firstLabel(goal) + ": " + firstValue(goal));
        second.setText(goal == null ? "" : secondLabel(goal) + ": " + secondValue(goal));
    }
}
