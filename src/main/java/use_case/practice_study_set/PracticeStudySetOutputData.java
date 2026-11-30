package use_case.practice_study_set;

/**
 * The Output Data for showing one flashcard of a practice session. It holds plain
 * copies of the flashcard's text, so outer layers never see the entities themselves.
 */
public class PracticeStudySetOutputData {
  private final String studySetName;
  private final String question;
  private final String answer;
  private final int cardNumber;
  private final int cardCount;
  private final Boolean result;
  private final boolean hasPrevious;
  private final boolean hasNext;

  /**
   * Creates output data.
   *
   * @param studySetName the name of the study set
   * @param question     the current flashcard's question
   * @param answer       the current flashcard's answer
   * @param cardNumber   the current flashcard's position, starting at 1
   * @param cardCount    the number of flashcards in the session
   * @param result       true for "Got it", false for "Still learning", null if not marked
   * @param hasPrevious  whether there is a flashcard before this one
   * @param hasNext      whether there is a flashcard after this one
   */
  public PracticeStudySetOutputData(String studySetName, String question, String answer,
                                    int cardNumber, int cardCount, Boolean result,
                                    boolean hasPrevious, boolean hasNext) {
    this.studySetName = studySetName;
    this.question = question;
    this.answer = answer;
    this.cardNumber = cardNumber;
    this.cardCount = cardCount;
    this.result = result;
    this.hasPrevious = hasPrevious;
    this.hasNext = hasNext;
  }

  /**
   * Returns the study set's name.
   *
   * @return the name of the study set
   */
  public String getStudySetName() { return studySetName; }

  /**
   * Returns the question.
   *
   * @return the current flashcard's question
   */
  public String getQuestion() { return question; }

  /**
   * Returns the answer.
   *
   * @return the current flashcard's answer
   */
  public String getAnswer() { return answer; }

  /**
   * Returns the current flashcard's position.
   *
   * @return the position of the current flashcard, starting at 1
   */
  public int getCardNumber() { return cardNumber; }

  /**
   * Returns the number of flashcards.
   *
   * @return how many flashcards are in the session
   */
  public int getCardCount() { return cardCount; }

  /**
   * Returns how the current flashcard was marked.
   *
   * @return true for "Got it", false for "Still learning", or null if not marked yet
   */
  public Boolean getResult() { return result; }

  /**
   * Returns whether there is a previous flashcard.
   *
   * @return true if the current flashcard is not the first one
   */
  public boolean hasPrevious() { return hasPrevious; }

  /**
   * Returns whether there is a next flashcard.
   *
   * @return true if the current flashcard is not the last one
   */
  public boolean hasNext() { return hasNext; }
}
