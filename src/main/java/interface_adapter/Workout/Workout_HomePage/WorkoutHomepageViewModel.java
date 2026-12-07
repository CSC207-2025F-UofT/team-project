package interface_adapter.Workout.Workout_HomePage;

import java.util.ArrayList;
import java.util.List;

public class WorkoutHomepageViewModel {

    public static final String VIEW_NAME = "workout homepage";

    public static final String WORKOUT_HOMEPAGE_HEADER = "Workout";

    public static final String WORKOUT_GOALS_HEADER = "Goals";

    public static final String WORKOUT_CHANGE_GOALS_LABEL = "change goals";

    public static final String WORKOUT_START_ROUTINE_LABEL = "Start Routine";

    public static final String WORKOUT_START_NEW_LABEL = "New Workout";

    private final List<WorkoutHomepageViewModelListener> listeners = new ArrayList<>();

    private WorkoutHomepageState workoutHomepageState = new WorkoutHomepageState();

    public WorkoutHomepageState getWorkoutHomepageState() {
        return workoutHomepageState;
    }

    public void setWorkoutHomepageState(WorkoutHomepageState workoutHomepageState) {
        this.workoutHomepageState = workoutHomepageState;
    }

    public void addListener(WorkoutHomepageViewModelListener listener) {
        listeners.add(listener);
    }

    public void notifyStateChanged() {
        for (WorkoutHomepageViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }

}
