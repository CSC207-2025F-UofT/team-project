package interface_adapter.remove_from_shortlist;

import use_case.remove_from_shortlist.RemoveFromShortlistInputBoundary;
import use_case.remove_from_shortlist.RemoveFromShortlistInputData;

/** Controller for the Remove from Shortlist use case. */
public final class RemoveFromShortlistController {

  private final RemoveFromShortlistInputBoundary interactor;

  /**
   * Constructs the controller.
   *
   * @param interactor the input boundary for the use case
   */
  public RemoveFromShortlistController(
      RemoveFromShortlistInputBoundary interactor) {
    this.interactor = interactor;
  }

  /**
   * Requests removal of a saved posting.
   *
   * @param userId the identifier of the user
   * @param postingId the stable identifier of the posting
   */
  public void execute(String userId, String postingId) {
    RemoveFromShortlistInputData inputData =
        new RemoveFromShortlistInputData(userId, postingId);

    interactor.execute(inputData);
  }
}
