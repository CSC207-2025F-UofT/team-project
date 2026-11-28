package interface_adapter.login;

/** Listens for changes to the login view model's state. */
public interface LoginViewModelListener {

  /**
   * The login state was updated.
   */
  void stateChanged();

}
