package interface_adapter.logged_in;

import java.util.ArrayList;
import java.util.List;

/**
 * The ViewModel holding who is logged in, for the views shown after login.
 */
public class LoggedInViewModel {

    private final List<LoggedInViewModelListener> listeners = new ArrayList<>();

    private LoggedInState state = new LoggedInState();

    public LoggedInState getState() {
        return this.state;
    }

    public void setState(LoggedInState state) {
        this.state = state;
    }

    public void addListener(LoggedInViewModelListener listener) {
        listeners.add(listener);
    }

    public void notifyStateChanged() {
        for (LoggedInViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }
}
