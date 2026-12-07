package interface_adapter.Workout.Workout_HomePage.Goal_Access;

import java.util.ArrayList;
import java.util.List;

public class GoalAccessViewModel {

    private final List<GoalAccessViewModelListener> listeners = new ArrayList<>();

    public static final String VIEW_NAME = "goal access";

    public static final String COMPLETE_BUTTON_LABEL = "COMPLETE";

    private GoalAccessState state = new GoalAccessState();

    public GoalAccessState getState() {return state;}

    public void setState(GoalAccessState state) {this.state = state;}

    public void addListener(GoalAccessViewModelListener listener) {
        listeners.add(listener);
    }

    public void notifyStateChanged() {
        for (GoalAccessViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }

}
