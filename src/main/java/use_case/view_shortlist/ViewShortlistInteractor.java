package use_case.view_shortlist;

import entity.JobPosting;
import java.util.List;
import java.util.Objects;

/** Interactor for retrieving a user's saved internship postings. */
public final class ViewShortlistInteractor implements ViewShortlistInputBoundary {

  private final ViewShortlistDataAccessInterface dataAccess;
  private final ViewShortlistOutputBoundary outputBoundary;

  /**
   * Constructs the interactor.
   *
   * @param dataAccess the shortlist data access interface
   * @param outputBoundary the output boundary
   */
  public ViewShortlistInteractor(
      ViewShortlistDataAccessInterface dataAccess,
      ViewShortlistOutputBoundary outputBoundary) {
    this.dataAccess = Objects.requireNonNull(dataAccess);
    this.outputBoundary = Objects.requireNonNull(outputBoundary);
  }

  @Override
  public void execute(ViewShortlistInputData inputData) {
    if (inputData == null
        || inputData.getUserId() == null
        || inputData.getUserId().isBlank()) {
      outputBoundary.prepareFailView("Create a profile before viewing your shortlist.");
      return;
    }

    try {
      List<JobPosting> postings = dataAccess.getSavedPostings(inputData.getUserId());

      ViewShortlistOutputData outputData = new ViewShortlistOutputData(postings);
      outputBoundary.prepareSuccessView(outputData);
    } catch (IllegalStateException exception) {
      outputBoundary.prepareFailView("Could not load your shortlist. Try again.");
    }
  }
}