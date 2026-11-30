package use_case.practice_study_set;

/**
 * The output boundary for the Practice Study Set use case.
 */
public interface PracticeStudySetOutputBoundary {
  /**
   * Prepares the view of one flashcard in the session.
   *
   * @param outputData the flashcard to show and the user's place in the session
   */
  void prepareCardView(PracticeStudySetOutputData outputData);

  /**
   * Prepares the summary shown at the end of a session.
   *
   * @param outputData how many flashcards were marked "Got it" and "Still learning"
   */
  void prepareSummaryView(PracticeSummaryOutputData outputData);

  /**
   * Prepares the fail view for the use case.
   *
   * @param errorMessage a message explaining the problem, suitable for the user
   */
  void prepareFailView(String errorMessage);
}
