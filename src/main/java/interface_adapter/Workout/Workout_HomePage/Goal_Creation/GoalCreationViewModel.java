package interface_adapter.Workout.Workout_HomePage.Goal_Creation;

import java.util.ArrayList;
import java.util.List;

public class GoalCreationViewModel {

    public static final String EXERCISE_INPUT_LABEL = "Exercise Name";

    public static final String GOAL_TYPE_LABEL = "Exercise Type";

    private final List<GoalCreationViewModelListener> listeners = new ArrayList<>();

    public static final String VIEW_NAME = "goal creation";

    private GoalCreationState state = new GoalCreationState();

    public GoalCreationState getState() {return state;}

    public void setState(GoalCreationState state) {this.state = state;}

    public void addListener(GoalCreationViewModelListener listener) {
        listeners.add(listener);
    }

    public void notifyStateChanged() {
        for (GoalCreationViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }
}
