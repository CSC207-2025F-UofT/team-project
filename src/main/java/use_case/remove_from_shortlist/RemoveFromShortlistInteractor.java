package use_case.remove_from_shortlist;

import entity.JobPosting;
import java.util.Objects;
import java.util.Optional;

/** Interactor for removing a saved internship posting from a user's shortlist. */
public final class RemoveFromShortlistInteractor
    implements RemoveFromShortlistInputBoundary {

  private final RemoveFromShortlistDataAccessInterface dataAccess;
  private final RemoveFromShortlistOutputBoundary outputBoundary;

  /**
   * Constructs the interactor.
   *
   * @param dataAccess the shortlist data access interface
   * @param outputBoundary the output boundary
   */
  public RemoveFromShortlistInteractor(
      RemoveFromShortlistDataAccessInterface dataAccess,
      RemoveFromShortlistOutputBoundary outputBoundary) {
    this.dataAccess = Objects.requireNonNull(dataAccess);
    this.outputBoundary = Objects.requireNonNull(outputBoundary);
  }

  @Override
  public void execute(RemoveFromShortlistInputData inputData) {
    if (inputData == null
        || inputData.getUserId() == null
        || inputData.getUserId().isBlank()
        || inputData.getPostingId() == null
        || inputData.getPostingId().isBlank()) {
      outputBoundary.prepareFailView("Invalid user or job posting.");
      return;
    }

    try {
      Optional<JobPosting> removed = dataAccess.removeIfPresent(
          inputData.getUserId(), inputData.getPostingId());

      if (removed.isEmpty()) {
        outputBoundary.prepareFailView(
            "This job posting is not in your shortlist.");
        return;
      }

      JobPosting posting = removed.get();
      RemoveFromShortlistOutputData outputData =
          new RemoveFromShortlistOutputData(
              posting.getStableId(), posting.getTitle());

      outputBoundary.prepareSuccessView(outputData);

    } catch (IllegalStateException exception) {
      outputBoundary.prepareFailView(
          "The job posting could not be removed.");
    }
  }
}