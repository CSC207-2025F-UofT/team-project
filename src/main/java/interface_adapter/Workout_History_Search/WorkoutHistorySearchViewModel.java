package interface_adapter.Workout_History_Search;

import java.util.ArrayList;
import java.util.List;

public class WorkoutHistorySearchViewModel {

    public static final String HEADER_LABEL = "Workout History";

    private final List<WorkoutHistorySearchViewModelListener> listeners = new ArrayList<>();

    public static final String VIEW_NAME = "workout history";

    public static final String SEARCH_BUTTON_LABEL = "search";

    private WorkoutHistorySearchState state = new WorkoutHistorySearchState();

    public WorkoutHistorySearchState getState() {return state;}

    public void setState(WorkoutHistorySearchState state) {this.state = state;}

    public void addListener(WorkoutHistorySearchViewModelListener listener) {
        listeners.add(listener);
    }

    public void notifyStateChanged() {
        for (WorkoutHistorySearchViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }
}
