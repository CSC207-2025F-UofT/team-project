package interface_adapter.Workout.Workout_HomePage.Goal_Complete;

import java.util.ArrayList;
import java.util.List;

public class GoalCompleteViewModel {

    public static final String KUDOS_LABEL = "Kudos!";

    private final List<GoalCompleteViewModelListener> listeners = new ArrayList<>();

    public static final String VIEW_NAME = "goal complete";

    private GoalCompleteState state = new GoalCompleteState();

    public GoalCompleteState getState() {return state;}

    public void setState(GoalCompleteState state) {this.state = state;}

    public void addListener(GoalCompleteViewModelListener listener) {
        listeners.add(listener);
    }

    public void notifyStateChanged() {
        for (GoalCompleteViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }
}
