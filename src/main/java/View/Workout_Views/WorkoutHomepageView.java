package View.Workout_Views;

import View.GlobalNavigationBar;
import entity.GoalType;
import interface_adapter.MasterViewListener;
import interface_adapter.MasterViewManager;
import interface_adapter.Workout.Workout_Create_New.WorkoutCreateNewController;
import interface_adapter.Workout.Workout_HomePage.Goal_Access.GoalAccessController;
import interface_adapter.Workout.Workout_HomePage.Goals_Access.GoalsAccessController;
import interface_adapter.Workout.Workout_HomePage.Goals_Change.GoalsChangeState;
import interface_adapter.Workout.Workout_HomePage.Goals_Change.GoalsChangeViewModel;
import interface_adapter.Workout.Workout_HomePage.WorkoutHomepageState;
import interface_adapter.Workout.Workout_HomePage.WorkoutHomepageViewModel;
import interface_adapter.Workout.Workout_HomePage.WorkoutHomepageViewModelListener;
import use_case.goal.GoalData;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.Comparator;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;
import java.util.Objects;

/** Workout landing page; use cases are connected after construction by AppBuilder. */
public final class WorkoutHomepageView extends JPanel
        implements MasterViewListener, WorkoutHomepageViewModelListener {
    public static final String VIEW_NAME = WorkoutHomepageViewModel.VIEW_NAME;
    private static final Color ACCENT = new Color(252, 82, 0);
    private static final Color PAGE_BACKGROUND = new Color(248, 248, 248);
    private static final Color INK = new Color(35, 35, 35);
    private static final Color COMPLETED_BACKGROUND = new Color(232, 247, 235);
    private static final Color COMPLETED_PRESSED = new Color(214, 239, 220);
    private static final Color COMPLETED_BORDER = new Color(171, 219, 181);
    private static final Color COMPLETED_CHECK = new Color(35, 133, 66);
    private static final double KG_PER_LB = 0.45359237;
    private static final double METRES_PER_MILE = 1609.344;

    private final MasterViewManager masterViewManager;
    private final WorkoutHomepageViewModel viewModel;
    private final GoalsChangeViewModel goalsChangeViewModel;
    private final JPanel goalContainer = new ScrollableGoalPanel();
    private final JLabel feedbackLabel = new JLabel(" ");
    private final JButton startRoutineButton = new JButton(WorkoutHomepageViewModel.WORKOUT_START_ROUTINE_LABEL);
    private final JButton newWorkoutButton = new JButton(WorkoutHomepageViewModel.WORKOUT_START_NEW_LABEL);

    private GoalsAccessController goalsAccessController;
    private WorkoutCreateNewController workoutCreateNewController;
    private GoalAccessController goalAccessController;
    private boolean refreshingGoals;

    public WorkoutHomepageView(MasterViewManager masterViewManager, WorkoutHomepageViewModel viewModel, GoalsChangeViewModel goalsChangeViewModel) {
        this.masterViewManager = Objects.requireNonNull(masterViewManager);
        this.viewModel = Objects.requireNonNull(viewModel);
        this.goalsChangeViewModel = Objects.requireNonNull(goalsChangeViewModel);
        setLayout(new BorderLayout());
        setBackground(PAGE_BACKGROUND);
        add(buildMainContent(), BorderLayout.CENTER);
        add(new GlobalNavigationBar(masterViewManager, VIEW_NAME), BorderLayout.SOUTH);
        masterViewManager.addListener(this);
        viewModel.addListener(this);
        stateChanged();
    }

    private JPanel buildMainContent() {
        JPanel content = new JPanel(new BorderLayout(0, 18));
        content.setBackground(PAGE_BACKGROUND);
        content.setBorder(BorderFactory.createEmptyBorder(24, 24, 18, 24));
        JLabel heading = new JLabel(WorkoutHomepageViewModel.WORKOUT_HOMEPAGE_HEADER);
        heading.setFont(heading.getFont().deriveFont(Font.BOLD, 28f));
        heading.setForeground(INK);
        content.add(heading, BorderLayout.NORTH);

        JPanel goals = new JPanel(new BorderLayout(0, 12));
        goals.setOpaque(false);
        JLabel goalsHeading = new JLabel(WorkoutHomepageViewModel.WORKOUT_GOALS_HEADER);
        goalsHeading.setFont(goalsHeading.getFont().deriveFont(Font.BOLD, 21f));
        goalsHeading.setForeground(INK);
        goals.add(goalsHeading, BorderLayout.NORTH);
        goalContainer.setLayout(new BoxLayout(goalContainer, BoxLayout.Y_AXIS));
        goalContainer.setBackground(PAGE_BACKGROUND);
        JScrollPane goalScroll = new JScrollPane(goalContainer);
        goalScroll.setBorder(BorderFactory.createEmptyBorder());
        goalScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        goalScroll.getVerticalScrollBar().setUnitIncrement(16);
        goalScroll.getViewport().setBackground(PAGE_BACKGROUND);
        goalScroll.setPreferredSize(new Dimension(320, 250));
        goals.add(goalScroll, BorderLayout.CENTER);

        JButton changeGoalsButton = new JButton(WorkoutHomepageViewModel.WORKOUT_CHANGE_GOALS_LABEL);
        changeGoalsButton.setForeground(ACCENT);
        changeGoalsButton.setBackground(Color.WHITE);
        changeGoalsButton.setPreferredSize(new Dimension(160, 38));
        changeGoalsButton.putClientProperty("JButton.buttonType", "roundRect");
        changeGoalsButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        changeGoalsButton.addActionListener(event -> {
            masterViewManager.setState(goalsChangeViewModel.VIEW_NAME);
            masterViewManager.notifyViewChanged();
        });
        JPanel changeRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        changeRow.setOpaque(false);
        changeRow.add(changeGoalsButton);
        goals.add(changeRow, BorderLayout.SOUTH);
        content.add(goals, BorderLayout.CENTER);

        JPanel footer = new JPanel();
        footer.setOpaque(false);
        footer.setLayout(new BoxLayout(footer, BoxLayout.Y_AXIS));
        feedbackLabel.setForeground(new Color(100, 100, 100));
        feedbackLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        footer.add(feedbackLabel);
        footer.add(Box.createVerticalStrut(6));
        JPanel actions = new JPanel(new GridLayout(1, 2, 1, 0)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D copy = (Graphics2D) g.create();
                copy.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                copy.setColor(ACCENT);
                copy.fillRoundRect(0, 0, getWidth(), getHeight(), 22, 22);
                copy.setColor(new Color(255, 255, 255, 150));
                copy.drawLine(getWidth() / 2, 8, getWidth() / 2, getHeight() - 8);
                copy.dispose();
                super.paintComponent(g);
            }
        };
        actions.setOpaque(false);
        actions.setAlignmentX(Component.LEFT_ALIGNMENT);
        actions.setPreferredSize(new Dimension(320, 58));
        actions.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));
        configureActionButton(startRoutineButton);
        configureActionButton(newWorkoutButton);
        startRoutineButton.addActionListener(event -> {
            // Notify MasterviewManager to change state to routine access view
            masterViewManager.setState("routines access");
            masterViewManager.notifyViewChanged();
        });
        newWorkoutButton.addActionListener(event -> {
            if (workoutCreateNewController == null) {
                throw new RuntimeException("WorkoutCreateNewController has not been injected!");
            }
            workoutCreateNewController.execute();});
        actions.add(startRoutineButton);
        actions.add(newWorkoutButton);
        footer.add(actions);
        content.add(footer, BorderLayout.SOUTH);
        return content;
    }

    // Injections
    public void setGoalsAccessController(GoalsAccessController goalsAccessController) {
        this.goalsAccessController = goalsAccessController;
    }

    public void setWorkoutCreateNewController(WorkoutCreateNewController workoutCreateNewController) {
        this.workoutCreateNewController = workoutCreateNewController;
    }

    public void setGoalAccessController(GoalAccessController goalAccessController) {
        this.goalAccessController = goalAccessController;
    }


    private void configureActionButton(JButton button) {
        button.setForeground(Color.WHITE);
        button.setFont(button.getFont().deriveFont(Font.BOLD, 14f));
        button.setContentAreaFilled(false);
        button.setBorder(BorderFactory.createEmptyBorder(8, 5, 8, 5));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    /** Rebuild only the goal cards, not the screen or bottom navigation. */
    public void renderGoals(List<GoalData> goals) {
        goalContainer.removeAll();
        if (goals != null) {
            // Stable display-only ordering: incomplete goals first.
            // Do not reorder the original ViewModel list.
            List<GoalData> orderedGoals = goals.stream()
                    .filter(Objects::nonNull)
                    .sorted(Comparator.comparing(GoalData::isCompleted))
                    .toList();
            for (GoalData goal : orderedGoals) {
                JButton card = createGoalCard(goal);
                card.addActionListener(event -> goalAccessController.execute(goal.getId()));
                goalContainer.add(card);
                goalContainer.add(Box.createVerticalStrut(10));
            }
        }
        if (goalContainer.getComponentCount() == 0) {
            JLabel empty = new JLabel("No goals yet. Change Goals to add one.");
            empty.setForeground(new Color(110, 110, 110));
            empty.setAlignmentX(Component.LEFT_ALIGNMENT);
            goalContainer.add(empty);
        }
        goalContainer.revalidate();
        goalContainer.repaint();
    }

    private JButton createGoalCard(GoalData goal) {
        final boolean completed = goal.isCompleted();
        String name = Objects.toString(goal.getExerciseName(), "");
        String type = Objects.toString(goal.getType(), "Not specified");
        double first = goal.getTargetRepsOrTime();
        double second = goal.getTargetWeightOrPace();

        // Convert only for display. GoalData retains the canonical stored values.
        String firstLabel = "Reps/Distance";
        String secondLabel = "Weight/Time";
        String firstValue = formatNumber(first);
        String secondValue = formatNumber(second);
        if (goal.getType() == GoalType.STRENGTH) {
            type = "Strength";
            firstLabel = "Reps";
            secondLabel = "Weight";
            secondValue = formatNumber(second / KG_PER_LB) + " lbs";
        } else if (goal.getType() == GoalType.RUNNING) {
            type = "Running";
            firstLabel = "Distance";
            secondLabel = "Time";
            firstValue = formatNumber(first / METRES_PER_MILE) + " miles";
            secondValue = formatDuration(second);
        }

        // HTML is used only to style the multiple lines inside a single clickable button.
        // Escape dynamic data so exercise names cannot be interpreted as HTML.
        String text = "<html><b>" + escapeHtml(name) + "</b><br>"
                + "<span style='color:#666666'>Type: " + escapeHtml(type) + "<br>"
                + firstLabel + ": " + escapeHtml(firstValue) + "<br>"
                + secondLabel + ": " + escapeHtml(secondValue) + "</span></html>";
        JButton card = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D copy = (Graphics2D) g.create();
                copy.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (completed) {
                    copy.setColor(getModel().isPressed()
                            ? COMPLETED_PRESSED : COMPLETED_BACKGROUND);
                } else {
                    copy.setColor(getModel().isPressed()
                            ? new Color(255, 237, 227) : Color.WHITE);
                }
                copy.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
                copy.setColor(completed ? COMPLETED_BORDER : new Color(230, 230, 230));
                copy.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
                copy.dispose();
                super.paintComponent(g);
                Graphics2D arrow = (Graphics2D) g.create();
                arrow.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                arrow.setColor(new Color(140, 140, 140));
                arrow.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                int x = getWidth() - 20;
                int y = getHeight() / 2;
                arrow.drawLine(x - 3, y - 5, x + 2, y);
                arrow.drawLine(x + 2, y, x - 3, y + 5);

                // Keep the navigation chevron and add a separate green check.
                if (completed) {
                    int checkX = x - 24;
                    arrow.setColor(COMPLETED_CHECK);
                    arrow.setStroke(new BasicStroke(2.5f,
                            BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    arrow.drawLine(checkX - 6, y, checkX - 2, y + 4);
                    arrow.drawLine(checkX - 2, y + 4, checkX + 7, y - 5);
                }
                arrow.dispose();
            }
        };
        card.setContentAreaFilled(false);
        card.setOpaque(false);
        card.setForeground(INK);
        card.setHorizontalAlignment(SwingConstants.LEFT);
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, completed ? 60 : 32));
        int height = Math.max(104, card.getPreferredSize().height);
        card.setPreferredSize(new Dimension(240, height));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, height));
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        card.getAccessibleContext().setAccessibleName(name + ", Type: " + type
                + ", " + firstLabel + ": " + firstValue
                + ", " + secondLabel + ": " + secondValue
                + (completed ? ", Completed" : ", Incomplete"));
        return card;
    }

    /** Round display values to at most two decimal places. */
    private static String formatNumber(double value) {
        if (!Double.isFinite(value)) return "—";
        return new DecimalFormat("0.##", DecimalFormatSymbols.getInstance(Locale.ROOT))
                .format(value);
    }

    /** Format a duration stored in seconds, without changing its stored value. */
    private static String formatDuration(double seconds) {
        if (!Double.isFinite(seconds) || seconds < 0 || seconds > Long.MAX_VALUE) return "—";
        long total = Math.round(seconds);
        return String.format(Locale.ROOT, "%d h %02d min %02d s",
                total / 3600, (total / 60) % 60, total % 60);
    }

    private static String escapeHtml(String text) {
        return text.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");
    }

    @Override public void viewChanged() {
        if (!VIEW_NAME.equals(masterViewManager.getCurrentViewName())) return;
        feedbackLabel.setText(" ");
        if (goalsAccessController != null && !refreshingGoals) {
            refreshingGoals = true;
            try { goalsAccessController.execute(); }
            finally { refreshingGoals = false; }
        }
    }

    @Override public void stateChanged() {
        WorkoutHomepageState state = viewModel.getWorkoutHomepageState();
        renderGoals(state == null ? null : state.getGoals());
        revalidate();
        repaint();
    }

    /** Keep cards as wide as the viewport; only the vertical axis scrolls. */
    private static final class ScrollableGoalPanel extends JPanel implements Scrollable {
        public Dimension getPreferredScrollableViewportSize() { return new Dimension(320, 250); }
        public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) { return 16; }
        public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
            return Math.max(16, visibleRect.height - 16);
        }
        public boolean getScrollableTracksViewportWidth() { return true; }
        public boolean getScrollableTracksViewportHeight() { return false; }
    }
}
