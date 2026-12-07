package interface_adapter.job_list;

/** Listener that is notified when the Job List View Model changes. */
public interface JobListViewModelListener {

  /** The JobList state was updated. */
  void stateChanged();
}
