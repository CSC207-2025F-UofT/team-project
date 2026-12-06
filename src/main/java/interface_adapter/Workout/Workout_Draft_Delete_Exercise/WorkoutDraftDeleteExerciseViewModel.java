package interface_adapter.Workout.Workout_Draft_Delete_Exercise;

import java.util.ArrayList;
import java.util.List;

public class WorkoutDraftDeleteExerciseViewModel {

    public static final String VIEW_NAME = "workout draft delete exercise";

    public static final String CONFIRMATION_LABEL = "Are you sure you want to delete this exercise?";

    public static final String CANCEL_BUTTON_LABEL = "cancel";

    public static final String DELETE_BUTTON_LABEL = "Delete";

    private final List<WorkoutDraftDeleteExerciseViewModelListener> listeners = new ArrayList<>();

    private WorkoutDraftDeleteExerciseState state = new WorkoutDraftDeleteExerciseState();

    public WorkoutDraftDeleteExerciseState getState() {return state;}

    public void setState(WorkoutDraftDeleteExerciseState state) {this.state = state;}

    public void addListener(WorkoutDraftDeleteExerciseViewModelListener listener) {
        listeners.add(listener);
    }

    public void notifyStateChanged() {
        for (WorkoutDraftDeleteExerciseViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }
}
