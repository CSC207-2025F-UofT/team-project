package interface_adapter.admin_signup;

/** Listens for changes to the admin signup view model's state. */
public interface AdminSignupViewModelListener {

  /**
   * The admin signup state was updated.
   */
  void stateChanged();

}
