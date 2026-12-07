package interface_adapter.view_shortlist;

import use_case.view_shortlist.ViewShortlistInputBoundary;
import use_case.view_shortlist.ViewShortlistInputData;

/** Controller for the View Shortlist use case. */
public final class ViewShortlistController {

  private final ViewShortlistInputBoundary interactor;

  /**
   * Constructs the controller.
   *
   * @param interactor the input boundary for the use case
   */
  public ViewShortlistController(ViewShortlistInputBoundary interactor) {
    this.interactor = interactor;
  }

  /**
   * Requests the saved internship postings for a user.
   *
   * @param userId the identifier of the user
   */
  public void execute(String userId) {
    ViewShortlistInputData inputData = new ViewShortlistInputData(userId);
    interactor.execute(inputData);
  }
}
