package interface_adapter.logged_in;


import java.util.ArrayList;
import java.util.List;

public class TutorLoggedInViewModel {
    /**
     * The ViewModel for the tutor logged in View.
     */
    private final List<TutorLoggedInViewModelListener> listeners = new ArrayList<>();

    public static final String VIEW_NAME = "tutor logged in";

    private TutorLoggedInState state = new TutorLoggedInState();

    public TutorLoggedInState getState() {
        return this.state;
    }

    public void setState(TutorLoggedInState state) {
        this.state = state;
    }

    public void addListener(TutorLoggedInViewModelListener listener) {
        listeners.add(listener);
    }

    public void notifyStateChanged() {
        for (TutorLoggedInViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }

    public String getViewName() {return VIEW_NAME;}
}
