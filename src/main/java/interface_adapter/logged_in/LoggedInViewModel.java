package interface_adapter.logged_in;
//TESTING YJ 2
import java.util.ArrayList;
import java.util.List;

public class LoggedInViewModel {
    public static final String VIEW_NAME = "logged in";

    private LoggedInState state = new LoggedInState();

    private final List<LoggedInViewModelListener> listeners = new ArrayList<>();

    public LoggedInState getState() {
        return state;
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
