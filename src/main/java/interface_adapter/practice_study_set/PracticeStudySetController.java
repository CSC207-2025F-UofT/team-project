package interface_adapter.practice_study_set;

import use_case.practice_study_set.PracticeStudySetInputBoundary;
import use_case.practice_study_set.PracticeStudySetInputData;

/**
 * The Controller for the Practice Study Set use case.
 */
public class PracticeStudySetController {
  private final PracticeStudySetInputBoundary interactor;

  /**
   * Creates the controller.
   *
   * @param interactor the use case to call
   */
  public PracticeStudySetController(PracticeStudySetInputBoundary interactor) {
    this.interactor = interactor;
  }

  /**
   * Asks the use case to start practising a study set.
   *
   * @param userId     the id of the logged-in user
   * @param studySetId the id of the study set the user chose to review
   * @param shuffle    true to practise the flashcards in a random order
   */
  public void start(String userId, String studySetId, boolean shuffle) {
    interactor.start(new PracticeStudySetInputData(userId, studySetId, shuffle));
  }

  /**
   * Marks the current flashcard "Got it".
   */
  public void markGotIt() { interactor.markCurrent(true); }

  /**
   * Marks the current flashcard "Still learning".
   */
  public void markStillLearning() { interactor.markCurrent(false); }

  /**
   * Moves to the next flashcard without marking the current one.
   */
  public void next() { interactor.next(); }

  /**
   * Moves to the previous flashcard.
   */
  public void previous() { interactor.previous(); }

  /**
   * Ends the session early and shows the summary.
   */
  public void endSession() { interactor.endSession(); }

  /**
   * Starts a new session with only the flashcards marked "Still learning".
   */
  public void practiceMissedCards() { interactor.practiceMissedCards(); }
}
