package interface_adapter.resume;

/** Notified whenever a resume screen's view model publishes new state. */
public interface ResumeStateListener {

  /** Called after the state changes. */
  void stateChanged();
}
