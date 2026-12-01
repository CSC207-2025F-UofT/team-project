package interface_adapter.history;

import java.util.ArrayList;
import java.util.List;

public class HistoryViewModel {

  public static final String VIEW_NAME = "history";

  private final List<HistoryViewModelListener> listeners =
          new ArrayList<>();

  private HistoryState state = new HistoryState();

  public HistoryState getState() {
    return state;
  }

  public void setState(HistoryState state) {
    this.state = state;
  }

  public void addListener(HistoryViewModelListener listener) {
    listeners.add(listener);
  }

  public void notifyStateChanged() {
    for (HistoryViewModelListener listener : listeners) {
      listener.stateChanged();
    }
  }
}
