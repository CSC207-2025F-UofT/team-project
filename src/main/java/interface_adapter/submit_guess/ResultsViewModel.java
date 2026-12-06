package interface_adapter.submit_guess;

import java.util.ArrayList;
import java.util.List;

//public class ResultsViewModel {
//  public static final String VIEW_NAME = "results";
//
//  private final List<SubmitGuessViewModelListener> listeners = new ArrayList<>();
//  private ResultsState state = new ResultsState();
//
//  public ResultsState getState() { return state; }
//
//  public void setState(ResultsState state) {
//    this.state = java.util.Objects.requireNonNull(state);
//  }
//
//  public void addListener(SubmitGuessViewModelListener listener) {
//    listeners.add(listener);
//  }
//
//  public void notifyStateChanged() {
//    for (SubmitGuessViewModelListener listener : new ArrayList<>(listeners)) {
//      listener.stateChanged();
//    }
//  }
//}