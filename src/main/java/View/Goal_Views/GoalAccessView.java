package View.Goal_Views;

import interface_adapter.MasterViewListener;
import interface_adapter.MasterViewManager;
import interface_adapter.Workout.Workout_HomePage.Goal_Access.*;
import interface_adapter.Workout.Workout_HomePage.Goal_Complete.GoalCompleteController;
import interface_adapter.Workout.Workout_HomePage.Goal_Delete.GoalDeleteController;
import use_case.goal.GoalData;
import javax.swing.*;
import java.awt.*;
import java.util.Objects;
import java.util.function.Consumer;

/** Displays one goal. GetGoal presenter supplies the data before navigation. */
public final class GoalAccessView extends JPanel implements MasterViewListener, GoalAccessViewModelListener {
    public static final String VIEW_NAME = GoalAccessViewModel.VIEW_NAME;
    private final MasterViewManager manager;
    private final GoalAccessViewModel viewModel;
    private GoalCompleteController completeController;
    private GoalDeleteController goalDeleteController;
    private final JLabel heading = new JLabel();
    private final JLabel exercise = new JLabel();
    private final JLabel first = new JLabel();
    private final JLabel second = new JLabel();
    private final JButton completeButton = GoalViewSupport.primary(GoalAccessViewModel.COMPLETE_BUTTON_LABEL);
    private final JButton discardButton = GoalViewSupport.link("Discard");

    public GoalAccessView(MasterViewManager manager, GoalAccessViewModel viewModel) {
        this.manager = Objects.requireNonNull(manager); this.viewModel = Objects.requireNonNull(viewModel);
        setLayout(new BorderLayout());
        JPanel page = GoalViewSupport.page();
        JButton back = GoalViewSupport.link("\u2190 Back");
        back.addActionListener(e -> GoalViewSupport.home(manager));
        discardButton.setToolTipText("Discard goal");
        discardButton.addActionListener(e -> {
            GoalData goal = viewModel.getState().getGoalData();
            if (goal != null && goalDeleteController != null) goalDeleteController.execute(goal.getId());
        });
        page.add(GoalViewSupport.header(heading, back, discardButton), BorderLayout.NORTH);
        exercise.setFont(exercise.getFont().deriveFont(Font.BOLD, 22f));
        JPanel body = new JPanel(new BorderLayout()); body.setOpaque(false);
        body.add(GoalViewSupport.detailCard(exercise, first, second), BorderLayout.NORTH);
        page.add(body, BorderLayout.CENTER);
        completeButton.addActionListener(e -> {
            GoalData goal = viewModel.getState().getGoalData();
            if (goal != null && !goal.isCompleted() && completeController != null) completeController.execute(goal.getId());
        });
        page.add(completeButton, BorderLayout.SOUTH); add(page);
        manager.addListener(this); viewModel.addListener(this); stateChanged();
    }
    public void setGoalCompleteController(GoalCompleteController controller) {
        completeController = Objects.requireNonNull(controller); stateChanged();
    }
    /** Future delete controller can be connected with controller::execute. */
    public void setDiscardGoalController(GoalDeleteController controller) {
        goalDeleteController = Objects.requireNonNull(controller);  stateChanged();
    }
    @Override public void viewChanged() {
        // Current GoalAccessPresenter only notifies navigation, not the ViewModel.
        // Render without executing GetGoal again (which would cause recursion).
        if (VIEW_NAME.equals(manager.getCurrentViewName())) stateChanged();
    }
    @Override public void stateChanged() {
        GoalData goal = viewModel.getState().getGoalData();
        heading.setText(goal == null ? "Goal" : GoalViewSupport.type(goal));
        GoalViewSupport.fill(goal, exercise, null, first, second);
        completeButton.setText(goal != null && goal.isCompleted() ? "COMPLETED" : GoalAccessViewModel.COMPLETE_BUTTON_LABEL);
        completeButton.setEnabled(goal != null && !goal.isCompleted() && completeController != null);
        discardButton.setEnabled(goal != null && goalDeleteController != null);
    }
}
