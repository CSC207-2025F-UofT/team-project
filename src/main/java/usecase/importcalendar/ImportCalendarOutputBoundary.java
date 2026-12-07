package usecase.importcalendar;

/** How the calendar import use case reports results. The presenter implements this. */
public interface ImportCalendarOutputBoundary {
  /**
   * Shows the saved events and a status message.
   *
   * @param outputData the events, how many were just imported, and the status message
   */
  void prepareSuccessView(ImportCalendarOutputData outputData);

  /**
   * Shows an error message.
   *
   * @param errorMessage what went wrong, in words the student can read
   */
  void prepareFailView(String errorMessage);
}
