package interface_adapter.login;

/** Listener that is notified when the Login View Model changes. */
public interface LoginViewModelListener {

  /** The login state was updated. */
  void stateChanged();
}
