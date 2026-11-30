package use_case.practice_study_set;

/**
 * The input boundary for the Practice Study Set use case (Use Case 7).
 */
public interface PracticeStudySetInputBoundary {
  /**
   * Starts a practice session on a study set (steps 1-2, extension 2b).
   *
   * @param inputData the user, the study set to practice, and whether to shuffle
   */
  void start(PracticeStudySetInputData inputData);

  /**
   * Records how the user did on the current flashcard, then shows the next one,
   * or the summary after the last one (steps 5-6 and 8).
   *
   * @param gotIt true for "Got it", false for "Still learning"
   */
  void markCurrent(boolean gotIt);

  /**
   * Shows the next flashcard without marking the current one.
   */
  void next();

  /**
   * Shows the previous flashcard (extension 6a).
   */
  void previous();

  /**
   * Ends the session early and shows the summary so far (extension 7a).
   */
  void endSession();

  /**
   * Starts a new session with only the flashcards marked "Still learning" (extension 8a).
   */
  void practiceMissedCards();
}
