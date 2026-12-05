package interface_adapter.job_filter;

import java.util.ArrayList;
import java.util.List;

/** The View Model for the Job Filter View. */
public class JobFilterViewModel {

  private final List<JobFilterViewModelListener> listeners = new ArrayList<>();

  public static final String VIEW_NAME = "job filter";

  private JobFilterState state = new JobFilterState(List.of(), null);

  public JobFilterState getState() {
    return this.state;
  }

  public void setState(JobFilterState state) {
    this.state = state;
  }

  /** Registers a listener to be notified when the state changes. */
  public void addListener(JobFilterViewModelListener listener) {
    listeners.add(listener);
  }

  /** Notifies all registered listeners that the state has changed. */
  public void notifyStateChanged() {
    for (JobFilterViewModelListener listener : listeners) {
      listener.stateChanged();
    }
  }
}
