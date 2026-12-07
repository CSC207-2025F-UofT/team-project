package use_case.view_profile;

/** Entry point of the View Profile use case. */
public interface ViewProfileInputBoundary {
  /** Loads the logged-in user's profile; the result goes to the output boundary. */
  void execute();
}
