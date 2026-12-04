package interface_adapter.view_profile;

import use_case.view_profile.ViewProfileInputBoundary;

/** Asks the View Profile use case to load the logged in user's profile. */
public class ViewProfileController {
  private final ViewProfileInputBoundary interactor;

  /** Creates a controller that forwards profile requests to the given use case. */
  public ViewProfileController(ViewProfileInputBoundary interactor) {
    this.interactor = interactor;
  }

  /** Asks the View Profile use case to show the logged-in user's profile. */
  public void execute() {
    interactor.execute();
  }
}