package interface_adapter.logged_in;

import java.util.ArrayList;
import java.util.List;

/** The View Model for the Logged In View. */
public class LoggedInViewModel {

  private final List<LoggedInViewModelListener> listeners = new ArrayList<>();

  public static final String VIEW_NAME = "logged in";

  private LoggedInState state = new LoggedInState();

  public LoggedInState getState() {
    return this.state;
  }

  public void setState(LoggedInState state) {
    this.state = state;
  }

  /** Registers a listener to be notified when the state changes. */
  public void addListener(LoggedInViewModelListener listener) {
    listeners.add(listener);
  }

  /** Notifies all registered listeners that the state has changed. */
  public void notifyStateChanged() {
    for (LoggedInViewModelListener listener : listeners) {
      listener.stateChanged();
    }
  }
}
