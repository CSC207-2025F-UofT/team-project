package interface_adapter.Search_exercise;

import java.util.ArrayList;
import java.util.List;

public class SearchExerciseViewModel {

    private final List<SearchExerciseViewModelListener> listeners = new ArrayList<>();

    public static final String VIEW_NAME = "search";

    private SearchExerciseState state = new SearchExerciseState();

    public SearchExerciseState getState() {return state;}

    public void setState(SearchExerciseState state) {this.state = state;}

    public void addListener(SearchExerciseViewModelListener listener) {
        listeners.add(listener);
    }

    public void notifyStateChanged() {
        for (SearchExerciseViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }
}
