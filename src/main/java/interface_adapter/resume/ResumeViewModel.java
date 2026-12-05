package interface_adapter.resume;

import java.util.ArrayList;
import java.util.List;

/**
 * Holds one resume screen's state and tells its listeners when it changes. The three resume
 * screens share this so their view models differ only in their state and labels.
 *
 * @param <S> the screen's state type
 */
public abstract class ResumeViewModel<S> {

  private final List<ResumeStateListener> listeners = new ArrayList<>();
  private S state;

  /**
   * Starts the view model with the screen's empty state.
   *
   * @param initialState the state before anything happens
   */
  protected ResumeViewModel(S initialState) {
    this.state = initialState;
  }

  public S getState() {
    return state;
  }

  public void setState(S state) {
    this.state = state;
  }

  /**
   * Registers a listener for state changes.
   *
   * @param listener called on every {@link #notifyListeners()}
   */
  public void addListener(ResumeStateListener listener) {
    listeners.add(listener);
  }

  /** Tells every listener that the state changed. */
  public void notifyListeners() {
    for (ResumeStateListener listener : listeners) {
      listener.stateChanged();
    }
  }
}
