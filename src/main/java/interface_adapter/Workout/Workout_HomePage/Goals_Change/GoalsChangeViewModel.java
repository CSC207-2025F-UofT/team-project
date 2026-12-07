package interface_adapter.Workout.Workout_HomePage.Goals_Change;

import java.util.ArrayList;
import java.util.List;

public class GoalsChangeViewModel {

    public static final String GOALS_HEADER = "Goals";

    public static final String CREATE_GOAL_BUTTON_LABEL = "Create Goal";

    private final List<GoalsChangeViewModelListener> listeners = new ArrayList<>();

    public static final String VIEW_NAME = "goals change";

    private GoalsChangeState state = new GoalsChangeState();

    public GoalsChangeState getState() {return state;}

    public void setState(GoalsChangeState state) {this.state = state;}

    public void addListener(GoalsChangeViewModelListener listener) {
        listeners.add(listener);
    }

    public void notifyStateChanged() {
        for (GoalsChangeViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }
}
