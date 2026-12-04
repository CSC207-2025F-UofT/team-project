package use_case.play_quiz;

/**
 * Input data for starting a quiz.
 */
public class StartQuizInputData {
  private final String quizId;

  /**
   * Creates the input data.
   * @param quizId the id of the quiz to play
   */
  public StartQuizInputData(String quizId) {
    this.quizId = quizId;
  }

  /**
   * Returns the id of the quiz to play.
   * @return the quiz id (may be null or blank if nothing was chosen)
   */
  public String getQuizId() {
    return quizId;
  }
}