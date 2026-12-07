package interface_adapter.signup;

/** Listener that is notified when the Signup View Model changes. */
public interface SignupViewModelListener {

  /** The signup state was updated. */
  void stateChanged();
}
