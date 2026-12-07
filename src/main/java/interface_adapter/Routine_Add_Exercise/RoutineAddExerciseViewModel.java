package interface_adapter.Routine_Add_Exercise;

import java.util.ArrayList;
import java.util.List;

public class RoutineAddExerciseViewModel {

    public static final String VIEW_NAME = "routine add exercise";

    public static final String EXERCISE_LABEL = "Exercise";

    public static final String SET_LABEL = "Sets";

    public static final String ADD_EXERCISE_LABEL = "+Add Exercise";

    public static final String CANCEL_BUTTON_LABEL = "cancel";

    private final List<RoutineAddExerciseViewModelListener> listeners = new ArrayList<>();

    private RoutineAddExerciseState state = new RoutineAddExerciseState();

    public RoutineAddExerciseState getState() {return state;}

    public void setState(RoutineAddExerciseState state) {this.state = state;}

    public void addListener(RoutineAddExerciseViewModelListener listener) {
        listeners.add(listener);
    }

    public void notifyStateChanged() {
        for (RoutineAddExerciseViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }
}
