package interface_adapter.logged_in;

/** Listener that is notified when the Logged In View Model changes. */
public interface LoggedInViewModelListener {

  /** The logged-in state was updated. */
  void stateChanged();

  /** A password change attempt occurred. */
  void passwordChanged();
}
