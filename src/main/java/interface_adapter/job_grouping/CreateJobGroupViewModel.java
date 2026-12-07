package interface_adapter.job_grouping;

import java.util.ArrayList;
import java.util.List;

/** The View Model for the Create Job Group View. */
public class CreateJobGroupViewModel {

  private final List<CreateJobGroupViewModelListener> listeners = new ArrayList<>();

  public static final String VIEW_NAME = "create job group";

  private CreateJobGroupViewModelState state = new CreateJobGroupViewModelState();

  public CreateJobGroupViewModelState getState() {
    return this.state;
  }

  public void setState(CreateJobGroupViewModelState state) {
    this.state = state;
  }

  /** Registers a listener to be notified when the state changes. */
  public void addListener(CreateJobGroupViewModelListener listener) {
    listeners.add(listener);
  }

  /** Notifies all registered listeners that the state has changed. */
  public void notifyStateChanged() {
    for (CreateJobGroupViewModelListener listener : listeners) {
      listener.stateChanged();
    }
  }
}
