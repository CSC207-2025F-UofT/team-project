package interface_adapter.logged_in;

import java.util.ArrayList;
import java.util.List;

public class StudentLoggedInViewModel {
    /**
     * The ViewModel for the Profile Creation View.
     */
    private final List<StudentLoggedInViewModelListener> listeners = new ArrayList<>();

    public static final String VIEW_NAME = "student logged in";

    private StudentLoggedInState state = new StudentLoggedInState();

    public StudentLoggedInState getState() {
        return this.state;
    }

    public void setState(StudentLoggedInState state) {
        this.state = state;
    }

    public void addListener(StudentLoggedInViewModelListener listener) {
        listeners.add(listener);
    }

    public void notifyStateChanged() {
        for (StudentLoggedInViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }

    public String getViewName() {return VIEW_NAME;}
}
