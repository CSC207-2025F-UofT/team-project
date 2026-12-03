package interface_adapter.Routine_Add_Exercise;

import interface_adapter.Routine_Add_Exercise.RoutineAddExerciseState;
import interface_adapter.Routine_Creation.RoutineCreationViewModelListener;

import java.util.ArrayList;
import java.util.List;

public class RoutineAddExerciseViewModel {

    public static final String VIEW_NAME = "routine add exercise";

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
