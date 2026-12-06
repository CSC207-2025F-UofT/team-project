package interface_adapter.signup;

/** Listens for changes to the signup view model's state. */
public interface SignupViewModelListener {

  /**
   * The signup state was updated.
   */
  void stateChanged();

}
