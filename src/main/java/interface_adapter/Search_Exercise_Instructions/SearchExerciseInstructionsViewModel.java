package interface_adapter.Search_Exercise_Instructions;

import java.util.ArrayList;
import java.util.List;

public class SearchExerciseInstructionsViewModel {

    private final List<SearchExerciseInstructionsViewModelListener> listeners = new ArrayList<>();

    private SearchExerciseInstructionsState state = new SearchExerciseInstructionsState();

    public SearchExerciseInstructionsState getState() {return state;}

    public void setState(SearchExerciseInstructionsState state) {this.state = state;}

    public void addListener(SearchExerciseInstructionsViewModelListener listener) {
        listeners.add(listener);
    }

    public void notifyStateChanged() {
        for (SearchExerciseInstructionsViewModelListener listener : listeners) {
            listener.instructionsChanged();
        }
    }
}
