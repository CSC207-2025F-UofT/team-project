package View.Routine_Views;

import interface_adapter.MasterViewListener;
import interface_adapter.MasterViewManager;
import interface_adapter.Routine_Add_Exercise.RoutineAddExerciseController;
import interface_adapter.Routine_Add_Exercise.RoutineAddExerciseViewModel;
import interface_adapter.Routine_Editing.GetRoutineController;
import interface_adapter.Routine_Editing.RoutineEditingState;
import interface_adapter.Routine_Editing.RoutineEditingViewModel;
import interface_adapter.Routine_Editing.RoutineEditingViewModelListener;
import interface_adapter.Search_Exercise_Instructions.SearchExerciseInstructionsController;
import interface_adapter.Search_Exercise_Instructions.SearchExerciseInstructionsViewModel;
import interface_adapter.Search_exercise.SearchExerciseController;
import interface_adapter.Search_exercise.SearchExerciseViewModel;

import javax.swing.*;
import java.awt.*;
import java.util.List;
// TODO: ADD OPTIONS BUTTON (THREE DOTS) top right to delete current routine
// TODO: MAKE EXERCISES CLICKABLE
public class RoutineEditingView extends JPanel implements MasterViewListener, RoutineEditingViewModelListener {

    public static final String VIEW_NAME = "routine editing";

    private static final Color ACCENT = new Color(252, 82, 0);
    private static final Color PAGE_BACKGROUND = new Color(248, 248, 248);

    private final MasterViewManager masterViewManager;
    private final RoutineEditingViewModel routineEditingViewModel;
    private final JLabel heading = new JLabel();
    private final JButton backButton = new JButton("\u2190 Back");
    private final JPanel exerciseContainer = new JPanel();
    private final JButton addExerciseButton = new JButton("+ Add Exercise");
    private final RoutineAddExerciseView routineAddExerciseView;

    private GetRoutineController getRoutineController = null;

    public RoutineEditingView(MasterViewManager masterViewManager,
                              RoutineEditingViewModel routineEditingViewModel,
                              RoutineAddExerciseViewModel routineAddExerciseViewModel) {
        this.masterViewManager = masterViewManager;
        this.routineEditingViewModel = routineEditingViewModel;
        setLayout(new BorderLayout());

        JPanel mainContent = buildMainContent();

        routineAddExerciseView = new RoutineAddExerciseView(routineAddExerciseViewModel,
                this::closeAddExerciseView);

        // Both children fill the same area; the palette layer is on top.
        JLayeredPane layers = new JLayeredPane() {
            @Override
            public void doLayout() {
                mainContent.setBounds(0, 0, getWidth(), getHeight());
                routineAddExerciseView.setBounds(0, 0, getWidth(), getHeight());
            }

            @Override
            public Dimension getPreferredSize() {
                return mainContent.getPreferredSize();
            }
        };
        layers.add(mainContent, JLayeredPane.DEFAULT_LAYER);
        layers.add(routineAddExerciseView, JLayeredPane.PALETTE_LAYER);
        add(layers, BorderLayout.CENTER);

        addExerciseButton.addActionListener(event -> {
            addExerciseButton.setEnabled(false);
            backButton.setEnabled(false);
            routineAddExerciseView.open(
                    routineEditingViewModel.getState().getCurrentRoutineName());
        });
        masterViewManager.addListener(this);
        routineEditingViewModel.addListener(this);
        stateChanged();
    }

    public void setRoutineEditingController(GetRoutineController getRoutineController) {
        this.getRoutineController = getRoutineController;
    }

    public void setRoutineAddExerciseController(RoutineAddExerciseController routineAddExerciseController) {
        this.routineAddExerciseView.setRoutineAddExerciseController(routineAddExerciseController);
    }

    public void setSearchExerciseUseCase(SearchExerciseController searchExerciseController, SearchExerciseViewModel searchExerciseViewModel) {
        this.routineAddExerciseView.setSearchExerciseUseCase(searchExerciseController, searchExerciseViewModel);
    }

    public void setSearchExerciseInstructionsUseCase(SearchExerciseInstructionsController searchExerciseInstructionsController, SearchExerciseInstructionsViewModel searchExerciseInstructionsViewModel) {
        this.routineAddExerciseView.setSearchExerciseInstructionsUseCase(searchExerciseInstructionsController, searchExerciseInstructionsViewModel);
    }

    private JPanel buildMainContent() {
        JPanel content = new JPanel(new BorderLayout(0, 20));
        content.setBackground(PAGE_BACKGROUND);
        content.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        heading.setText(routineEditingViewModel.getState().getCurrentRoutineName());
        heading.setFont(heading.getFont().deriveFont(Font.BOLD, 28f));
        // Stack the navigation row above the routine title.
        JPanel header = new JPanel(new BorderLayout(0, 10));
        header.setOpaque(false);

        JPanel navigationRow = new JPanel(new BorderLayout());
        navigationRow.setOpaque(false);
        backButton.setForeground(ACCENT);
        backButton.setContentAreaFilled(false);
        backButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        backButton.setToolTipText("Return to routines");
        backButton.addActionListener(event -> {
            // Use the registered RoutineAccessView card name.
            masterViewManager.setState("routines access");
            masterViewManager.notifyViewChanged();
        });
        navigationRow.add(backButton, BorderLayout.WEST);

        header.add(navigationRow, BorderLayout.NORTH);
        header.add(heading, BorderLayout.CENTER);
        content.add(header, BorderLayout.NORTH);

        exerciseContainer.setLayout(new BoxLayout(exerciseContainer, BoxLayout.Y_AXIS));
        exerciseContainer.setBackground(PAGE_BACKGROUND);
        JScrollPane scrollPane = new JScrollPane(exerciseContainer);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        content.add(scrollPane, BorderLayout.CENTER);

        addExerciseButton.setPreferredSize(new Dimension(200, 48));
        addExerciseButton.setBackground(ACCENT);
        addExerciseButton.setForeground(Color.WHITE);
        addExerciseButton.putClientProperty("JButton.buttonType", "roundRect");
        content.add(addExerciseButton, BorderLayout.SOUTH);
        return content;
    }

    /** Render display names from exercise-list presenter/view model. */
    public void renderExercises(List<String> exerciseNames) {
        exerciseContainer.removeAll();
        if (exerciseNames.isEmpty()) {
            JLabel empty = new JLabel("No exercises yet.");
            empty.setAlignmentX(Component.LEFT_ALIGNMENT);
            exerciseContainer.add(empty);
        }
        for (String exerciseName : exerciseNames) {
            JPanel card = new JPanel(new BorderLayout()) {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D copy = (Graphics2D) g.create();
                    copy.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                            RenderingHints.VALUE_ANTIALIAS_ON);
                    copy.setColor(Color.WHITE);
                    copy.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);
                    copy.dispose();
                    super.paintComponent(g);
                }
            };
            card.setOpaque(false);
            card.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
            card.setAlignmentX(Component.LEFT_ALIGNMENT);
            card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 72));
            card.setPreferredSize(new Dimension(240, 72));
            card.add(new JLabel(exerciseName), BorderLayout.CENTER);
            exerciseContainer.add(card);
            exerciseContainer.add(Box.createVerticalStrut(12));
        }
        exerciseContainer.revalidate();
        exerciseContainer.repaint();
    }

    private void closeAddExerciseView() {
        routineAddExerciseView.close();
        addExerciseButton.setEnabled(true);
        backButton.setEnabled(true);
        if (isShowing()) {
            addExerciseButton.requestFocusInWindow();
        }
    }

    @Override
    public void viewChanged() {
        // The add-exercise presenter notifies even when returning to this same card.
        closeAddExerciseView();
        if (VIEW_NAME.equals(masterViewManager.getCurrentViewName())
                && getRoutineController != null) {
            String routineName = routineEditingViewModel.getState().getCurrentRoutineName();
            if (routineName != null && !routineName.isBlank()) {
                getRoutineController.execute(routineName);
            }
        }
    }

    @Override
    public void stateChanged() {
        // Update the persistent heading and exercise cards from the new state.
        final RoutineEditingState state = routineEditingViewModel.getState();
        heading.setText(state.getCurrentRoutineName());
        renderExercises(state.getExercises() == null ? List.of() : state.getExercises());
    }
}



