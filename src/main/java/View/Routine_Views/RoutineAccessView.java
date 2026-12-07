package View.Routine_Views;

import View.Exercise_Views.ExerciseDisplay;
import interface_adapter.MasterViewListener;
import interface_adapter.MasterViewManager;
import interface_adapter.Exercise_Access.ExerciseAccessState;
import interface_adapter.Exercise_Access.ExerciseAccessViewModel;
import interface_adapter.Routine_Access.RoutineAccessState;
import interface_adapter.Routine_Access.RoutineAccessViewModel;
import interface_adapter.Routine_Access.RoutineAccessViewModelListener;
import interface_adapter.Routine_Editing.GetRoutineController;
import interface_adapter.Routine_Editing.RoutineEditingViewModel;
import interface_adapter.Routines_Access.RoutinesAccessViewModel;
import interface_adapter.Routines_Delete_Routine.RoutinesDeleteRoutineController;
import interface_adapter.Workout.Workout_Use_Routine.WorkoutUseRoutineController;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.Objects;
import java.util.logging.Level;
import java.util.logging.Logger;

/** One routine, distinct from the routines list and the routine editor. */
public final class RoutineAccessView extends JPanel implements MasterViewListener, RoutineAccessViewModelListener {
    public static final String VIEW_NAME = RoutineAccessViewModel.VIEW_NAME;
    private static final Color ACCENT = new Color(252, 82, 0);
    private static final Color PAGE_BACKGROUND = new Color(248, 248, 248);
    private static final Color DELETE = new Color(190, 43, 43);
    private final MasterViewManager manager;
    private final RoutineAccessViewModel viewModel;
    private final ExerciseAccessViewModel exerciseAccessViewModel;
    private final JLabel heading = new JLabel("Routine");
    private final JLabel error = new JLabel(" ");
    private final JButton backButton = new JButton("\u2190 Back");
    private final JButton editRoutineButton = new JButton("<html><u>Edit Routine</u></html>");
    private final JButton deleteRoutineButton = new JButton("Delete Routine");
    private final JButton useRoutineButton = new JButton("Start Workout / Add to Workout");
    private final JPanel exerciseContainer = new JPanel();
    private final JPanel overlay;
    private final JLabel promptTitle = new JLabel();
    private final JTextArea promptText = new JTextArea();
    private final JButton primaryChoice = new JButton();
    private final JButton secondaryChoice = new JButton();
    private final JButton cancelChoice = new JButton("Cancel");
    private GetRoutineController routineAccessController;
    private GetRoutineController routineEditingController;
    private WorkoutUseRoutineController workoutUseRoutineController;
    private RoutinesDeleteRoutineController routinesDeleteRoutineController;
    private boolean busy, refreshing;
    private String previousView;
    private Runnable primaryAction, secondaryAction;

    public RoutineAccessView(MasterViewManager manager, RoutineAccessViewModel viewModel,
                             ExerciseAccessViewModel exerciseAccessViewModel) {
        this.manager = Objects.requireNonNull(manager);
        this.viewModel = Objects.requireNonNull(viewModel);
        this.exerciseAccessViewModel = Objects.requireNonNull(exerciseAccessViewModel);
        previousView = manager.getCurrentViewName();
        setLayout(new BorderLayout());
        JPanel content = buildMainContent();
        overlay = buildOverlay();
        JLayeredPane layers = new JLayeredPane() {
            @Override public void doLayout() {
                content.setBounds(0, 0, getWidth(), getHeight());
                overlay.setBounds(0, 0, getWidth(), getHeight());
            }
            @Override public Dimension getPreferredSize() { return content.getPreferredSize(); }
        };
        layers.add(content, JLayeredPane.DEFAULT_LAYER);
        layers.add(overlay, JLayeredPane.PALETTE_LAYER);
        add(layers, BorderLayout.CENTER);
        overlay.setVisible(false);
        backButton.addActionListener(e -> {
            if (backButton.isEnabled() && active()) navigate(RoutinesAccessViewModel.VIEW_NAME);
        });
        editRoutineButton.addActionListener(e -> editRoutine());
        useRoutineButton.addActionListener(e -> showNameChoice());
        deleteRoutineButton.addActionListener(e -> showDeleteChoice());
        viewModel.addListener(this);
        manager.addListener(this);
        stateChanged();
    }

    public void setRoutineAccessController(GetRoutineController controller) {
        routineAccessController = Objects.requireNonNull(controller);
    }
    public void setRoutineEditingController(GetRoutineController controller) {
        routineEditingController = Objects.requireNonNull(controller);
        updateButtons();
    }
    public void setWorkoutUseRoutineController(WorkoutUseRoutineController controller) {
        workoutUseRoutineController = Objects.requireNonNull(controller); updateButtons();
    }
    public void setRoutinesDeleteRoutineController(RoutinesDeleteRoutineController controller) {
        routinesDeleteRoutineController = Objects.requireNonNull(controller); updateButtons();
    }
    private boolean active() { return VIEW_NAME.equals(manager.getCurrentViewName()); }
    private static boolean present(String value) { return value != null && !value.isBlank(); }
    private void navigate(String destination) { manager.setState(destination); manager.notifyViewChanged(); }

    private JPanel buildMainContent() {
        JPanel content = new JPanel(new BorderLayout(0, 20));
        content.setBackground(PAGE_BACKGROUND);
        content.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        heading.putClientProperty("html.disable", Boolean.TRUE);
        heading.setFont(heading.getFont().deriveFont(Font.BOLD, 28f));
        JPanel header = new JPanel(new BorderLayout(0, 10)); header.setOpaque(false);
        JPanel navigation = new JPanel(new BorderLayout()); navigation.setOpaque(false);
        styleLink(backButton, ACCENT); styleLink(deleteRoutineButton, DELETE);
        navigation.add(backButton, BorderLayout.WEST); navigation.add(deleteRoutineButton, BorderLayout.EAST);
        header.add(navigation, BorderLayout.NORTH); header.add(heading, BorderLayout.CENTER);
        // A small text link below the routine title, above its exercises.
        styleLink(editRoutineButton, ACCENT);
        editRoutineButton.setFont(editRoutineButton.getFont().deriveFont(Font.PLAIN, 13f));
        editRoutineButton.setBorder(BorderFactory.createEmptyBorder(2, 0, 2, 0));
        editRoutineButton.setBorderPainted(false);
        editRoutineButton.getAccessibleContext().setAccessibleName("Edit Routine");
        JPanel editRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        editRow.setOpaque(false);
        editRow.add(editRoutineButton);
        header.add(editRow, BorderLayout.SOUTH);
        content.add(header, BorderLayout.NORTH);
        exerciseContainer.setLayout(new BoxLayout(exerciseContainer, BoxLayout.Y_AXIS));
        exerciseContainer.setBackground(PAGE_BACKGROUND);
        JScrollPane scroll = new JScrollPane(exerciseContainer);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        content.add(scroll, BorderLayout.CENTER);
        stylePrimary(useRoutineButton, ACCENT);
        error.setForeground(DELETE); error.putClientProperty("html.disable", Boolean.TRUE);
        error.setVisible(false);
        JPanel footer = new JPanel(new BorderLayout(0, 6)); footer.setOpaque(false);
        footer.add(error, BorderLayout.NORTH); footer.add(useRoutineButton, BorderLayout.CENTER);
        content.add(footer, BorderLayout.SOUTH);
        return content;
    }
    private static void styleLink(JButton button, Color color) {
        button.setForeground(color); button.setContentAreaFilled(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }
    private static void stylePrimary(JButton button, Color color) {
        button.setBackground(color); button.setForeground(Color.WHITE);
        button.setFont(button.getFont().deriveFont(Font.BOLD, 14f));
        button.setPreferredSize(new Dimension(260, 48));
        button.putClientProperty("JButton.buttonType", "roundRect");
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    private JPanel buildOverlay() {
        JPanel panel = new JPanel(new GridBagLayout()) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g); Graphics2D copy = (Graphics2D) g.create();
                copy.setColor(new Color(0, 0, 0, 100));
                copy.fillRect(0, 0, getWidth(), getHeight()); copy.dispose();
            }
        };
        panel.setOpaque(false);
        panel.setFocusCycleRoot(true);
        panel.setFocusTraversalPolicy(new LayoutFocusTraversalPolicy());
        panel.addMouseListener(new MouseAdapter() {});
        panel.addMouseMotionListener(new MouseAdapter() {});
        panel.addMouseWheelListener(e -> e.consume());
        JPanel form = new JPanel(new BorderLayout(0, 14)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D copy = (Graphics2D) g.create();
                copy.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                copy.setColor(Color.WHITE); copy.fillRoundRect(0, 0, getWidth(), getHeight(), 24, 24);
                copy.dispose(); super.paintComponent(g);
            }
        };
        form.setOpaque(false); form.setBorder(BorderFactory.createEmptyBorder(22, 24, 22, 24));
        promptTitle.setFont(promptTitle.getFont().deriveFont(Font.BOLD, 22f));
        form.add(promptTitle, BorderLayout.NORTH);
        promptText.setEditable(false); promptText.setOpaque(false); promptText.setLineWrap(true);
        promptText.setWrapStyleWord(true); promptText.setRows(4); promptText.setColumns(22);
        promptText.setFont(UIManager.getFont("Label.font"));
        JScrollPane promptScroll = new JScrollPane(promptText);
        promptScroll.setBorder(BorderFactory.createEmptyBorder()); promptScroll.setOpaque(false);
        promptScroll.getViewport().setOpaque(false);
        form.add(promptScroll, BorderLayout.CENTER);
        JPanel choices = new JPanel(); choices.setOpaque(false);
        choices.setLayout(new BoxLayout(choices, BoxLayout.Y_AXIS));
        for (JButton button : new JButton[]{primaryChoice, secondaryChoice, cancelChoice}) {
            button.setAlignmentX(Component.CENTER_ALIGNMENT);
            button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
            choices.add(button); choices.add(Box.createVerticalStrut(8));
        }
        form.add(choices, BorderLayout.SOUTH);
        primaryChoice.addActionListener(e -> choose(primaryAction));
        secondaryChoice.addActionListener(e -> choose(secondaryAction));
        cancelChoice.addActionListener(e -> closeOverlay());
        panel.getInputMap(WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "cancelChoice");
        panel.getActionMap().put("cancelChoice", new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) { closeOverlay(); }
        });
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.insets = new Insets(12, 12, 12, 12);
        constraints.weightx = 1; constraints.fill = GridBagConstraints.HORIZONTAL;
        JPanel wrapper = new JPanel(new GridBagLayout()); wrapper.setOpaque(false);
        wrapper.add(form); panel.add(wrapper, constraints);
        return panel;
    }
    private void editRoutine() {
        if (!active() || !editRoutineButton.isEnabled()) return;
        final String name = viewModel.getState().getRoutineName();
        busy = true;
        error.setVisible(false);
        updateButtons();
        try {
            // The editing presenter populates the editor and changes the active card.
            routineEditingController.execute(name);
        } catch (RuntimeException ex) {
            showError("Unable to open routine editor. Please try again.", ex);
        } finally {
            busy = false;
            updateButtons();
        }
    }
    private void showNameChoice() {
        if (!active() || !useRoutineButton.isEnabled()) return;
        RoutineAccessState state = viewModel.getState();
        final String routineId = state.getRoutineId();
        final String name = state.getRoutineName();
        showChoice("Workout name", "Use \"" + name + "\" as the workout name?\n\nOtherwise keep the current workout name, or use the default date for a new workout.",
                "Use routine name", "Keep current / default name", ACCENT,
                () -> workoutUseRoutineController.execute(routineId, true),
                () -> workoutUseRoutineController.execute(routineId, false));
    }
    private void showDeleteChoice() {
        if (!active() || !deleteRoutineButton.isEnabled()) return;
        final String name = viewModel.getState().getRoutineName();
        showChoice("Delete routine?", "Delete \"" + name + "\" from your saved routines?",
                "Delete Routine", null, DELETE,
                () -> routinesDeleteRoutineController.execute(name), null);
    }
    private void showChoice(String title, String text, String primary, String secondary, Color color,
                            Runnable onPrimary, Runnable onSecondary) {
        error.setVisible(false); promptTitle.setText(title); promptText.setText(text); promptText.setCaretPosition(0);
        primaryChoice.setText(primary); stylePrimary(primaryChoice, color);
        secondaryChoice.setText(secondary); secondaryChoice.setVisible(secondary != null);
        primaryAction = onPrimary; secondaryAction = onSecondary;
        overlay.setVisible(true); updateButtons(); revalidate(); repaint();
        SwingUtilities.invokeLater(() -> { if (overlay.isShowing()) cancelChoice.requestFocusInWindow(); });
    }
    private void closeOverlay() {
        overlay.setVisible(false); primaryAction = null; secondaryAction = null;
        updateButtons(); revalidate(); repaint();
    }
    private void choose(Runnable action) {
        if (!active() || busy || !overlay.isVisible() || action == null) return;
        closeOverlay(); busy = true; updateButtons();
        try { action.run(); }
        catch (RuntimeException ex) { showError("Unable to complete this action. Please try again.", ex); }
        finally { busy = false; updateButtons(); }
    }
    private void showError(String message, RuntimeException ex) {
        error.setText(message); error.setVisible(true);
        Logger.getLogger(getClass().getName()).log(Level.WARNING, message, ex);
    }
    private void openExercise(RoutineAccessState.Entry entry) {
        if (!active() || busy || refreshing || overlay.isVisible()) return;
        ExerciseAccessState state = new ExerciseAccessState();
        state.setExercise(entry.data());
        state.setRoutineExerciseName(entry.name());
        state.setRoutineName(viewModel.getState().getRoutineName());
        state.setViewCaller(VIEW_NAME);
        exerciseAccessViewModel.setState(state); exerciseAccessViewModel.notifyStateChanged();
        navigate(ExerciseAccessViewModel.VIEW_NAME);
    }
    private JButton createExerciseCard(RoutineAccessState.Entry entry) {
        JButton card = new JButton(entry.data() == null ? entry.name() : ExerciseDisplay.cardText(entry.data())) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D copy = (Graphics2D) g.create();
                copy.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                copy.setColor(getModel().isPressed() ? new Color(255,225,208)
                        : getModel().isRollover() ? new Color(255,241,233) : Color.WHITE);
                copy.fillRoundRect(0,0,getWidth(),getHeight(),18,18);
                if (isFocusOwner()) { copy.setColor(ACCENT); copy.drawRoundRect(1,1,getWidth()-3,getHeight()-3,18,18); }
                copy.dispose(); super.paintComponent(g);
            }
        };
        if (entry.data() == null) card.putClientProperty("html.disable", Boolean.TRUE);
        card.setOpaque(false); card.setContentAreaFilled(false); card.setBorderPainted(false);
        card.setHorizontalAlignment(SwingConstants.LEFT); card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setBorder(BorderFactory.createEmptyBorder(12,16,12,16)); card.setRolloverEnabled(true);
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        int height = entry.data() == null ? 60 : 112;
        card.setPreferredSize(new Dimension(240,height)); card.setMaximumSize(new Dimension(Integer.MAX_VALUE,height));
        card.addActionListener(e -> openExercise(entry)); return card;
    }
    private void updateButtons() {
        boolean available = !busy && !refreshing && !overlay.isVisible();
        RoutineAccessState state = viewModel.getState();
        boolean selected = present(state.getRoutineName());
        backButton.setEnabled(available);
        editRoutineButton.setEnabled(available && selected && routineEditingController != null);
        deleteRoutineButton.setEnabled(available && selected && routinesDeleteRoutineController != null);
        useRoutineButton.setEnabled(available && selected && present(state.getRoutineId()) && workoutUseRoutineController != null);
        for (Component child : exerciseContainer.getComponents()) if (child instanceof JButton button) button.setEnabled(available && selected);
    }
    @Override public void stateChanged() {
        RoutineAccessState state = viewModel.getState();
        heading.setText(Objects.toString(state.getRoutineName(), "Routine"));
        exerciseContainer.removeAll();
        if (state.getExercises().isEmpty()) {
            JLabel empty = new JLabel("No exercises yet."); empty.setAlignmentX(Component.LEFT_ALIGNMENT);
            exerciseContainer.add(empty);
        } else for (RoutineAccessState.Entry entry : state.getExercises()) {
            exerciseContainer.add(createExerciseCard(entry)); exerciseContainer.add(Box.createVerticalStrut(12));
        }
        error.setVisible(false); updateButtons(); exerciseContainer.revalidate(); exerciseContainer.repaint();
    }
    @Override public void viewChanged() {
        String current = manager.getCurrentViewName();
        String old = previousView; previousView = current;
        if (!VIEW_NAME.equals(current)) { closeOverlay(); return; }
        // Refresh after returning directly from exercise details or the routine editor.
        if ((ExerciseAccessViewModel.VIEW_NAME.equals(old) || RoutineEditingViewModel.VIEW_NAME.equals(old))
                && !refreshing && routineAccessController != null) {
            String name = viewModel.getState().getRoutineName();
            if (present(name)) {
                refreshing = true; updateButtons();
                try { routineAccessController.execute(name); }
                catch (RuntimeException ex) {
                    viewModel.getState().setExercises(java.util.List.of()); stateChanged();
                    showError("Unable to refresh routine. Return to the list and reopen it.", ex);
                } finally { refreshing = false; updateButtons(); }
            }
        }
    }
}
