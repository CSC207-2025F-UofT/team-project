package interface_adapter.Workout.Workout_Draft_Add_Exercise;

import interface_adapter.Routine_Add_Exercise.RoutineAddExerciseState;
import interface_adapter.Routine_Add_Exercise.RoutineAddExerciseViewModelListener;
import interface_adapter.Workout.WorkoutDraftState;

import java.util.ArrayList;
import java.util.List;

public class WorkoutDraftAddExerciseViewModel {
    public static final String VIEW_NAME = "workout draft add exercise";

    public static final String EXERCISE_LABEL = "Exercise";

    public static final String SET_LABEL = "Sets";

    public static final String ADD_EXERCISE_LABEL = "+Add Exercise";

    public static final String CANCEL_BUTTON_LABEL = "cancel";

    private final List<WorkoutDraftAddExerciseViewModelListener> listeners = new ArrayList<>();

    private WorkoutDraftAddExerciseState state = new WorkoutDraftAddExerciseState();

    public WorkoutDraftAddExerciseState getState() {return state;}

    public void setState(WorkoutDraftAddExerciseState state) {this.state = state;}

    public void addListener(WorkoutDraftAddExerciseViewModelListener listener) {
        listeners.add(listener);
    }

    public void notifyStateChanged() {
        for (WorkoutDraftAddExerciseViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }
}
