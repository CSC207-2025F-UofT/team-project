package use_case.practice_study_set;

/**
 * The Output Data for the summary at the end of a practice session.
 */
public class PracticeSummaryOutputData {
  private final String studySetName;
  private final int gotItCount;
  private final int stillLearningCount;
  private final int cardCount;

  /**
   * Creates output data.
   *
   * @param studySetName       the name of the study set
   * @param gotItCount         how many flashcards were marked "Got it"
   * @param stillLearningCount how many flashcards were marked "Still learning"
   * @param cardCount          how many flashcards were in the session
   */
  public PracticeSummaryOutputData(String studySetName, int gotItCount,
                                   int stillLearningCount, int cardCount) {
    this.studySetName = studySetName;
    this.gotItCount = gotItCount;
    this.stillLearningCount = stillLearningCount;
    this.cardCount = cardCount;
  }

  /**
   * Returns the study set's name.
   *
   * @return the name of the study set
   */
  public String getStudySetName() { return studySetName; }

  /**
   * Returns the "Got it" count.
   *
   * @return how many flashcards were marked "Got it"
   */
  public int getGotItCount() { return gotItCount; }

  /**
   * Returns the "Still learning" count.
   *
   * @return how many flashcards were marked "Still learning"
   */
  public int getStillLearningCount() { return stillLearningCount; }

  /**
   * Returns the number of flashcards in the session.
   *
   * @return how many flashcards were in the session, marked or not
   */
  public int getCardCount() { return cardCount; }
}
