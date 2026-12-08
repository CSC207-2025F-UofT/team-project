package usecase.editevents;

/** How the view and edit schedule use case reports results. The presenter implements this. */
public interface EditEventsOutputBoundary {
  /**
   * Shows the schedule and, if one was viewed or edited, a single block's details.
   *
   * @param output the blocks to show
   */
  void prepareSuccessView(EditEventsOutputData output);

  /**
   * Shows an error message, leaving the schedule as it was.
   *
   * @param errorMessage what went wrong, in words the student can read
   */
  void prepareFailView(String errorMessage);
}
