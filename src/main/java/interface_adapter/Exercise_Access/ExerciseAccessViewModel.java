package interface_adapter.Exercise_Access;

import java.util.ArrayList;
import java.util.List;

public class ExerciseAccessViewModel {

    private final List<ExerciseAccessViewModelListener> listeners = new ArrayList<>();

    public static final String VIEW_NAME = "exercise access";

    public static final String DELETE_BUTTON_LABEL = "Delete Exercise";

    private ExerciseAccessState state = new ExerciseAccessState();

    public ExerciseAccessState getState() {return state;}

    public void setState(ExerciseAccessState state) {this.state = state;}

    public void addListener(ExerciseAccessViewModelListener listener) {
        listeners.add(listener);
    }

    public void notifyStateChanged() {
        for (ExerciseAccessViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }
}
