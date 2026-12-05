package use_case.play_quiz;

/**
 * Output data for when the last question has been answered and the attempt is saved.
 */
public class QuizCompletedOutputData {
  private final String attemptId;
  private final String quizId;
  private final String quizName;
  private final int score;
  private final int totalQuestions;

  /**
   * Creates the output data.
   * @param attemptId the id of the saved attempt
   * @param quizId the id of the quiz that was played
   * @param quizName the name of the quiz that was played
   * @param score how many questions were answered correctly
   * @param totalQuestions how many questions the quiz has
   */
  public QuizCompletedOutputData(String attemptId, String quizId, String quizName,
                                 int score, int totalQuestions) {
    this.attemptId = attemptId;
    this.quizId = quizId;
    this.quizName = quizName;
    this.score = score;
    this.totalQuestions = totalQuestions;
  }

  /**
   * Returns the id of the saved attempt, or an empty string if it couldn't be saved.
   * @return the attempt id
   */
  public String getAttemptId() {
    return attemptId;
  }

  /**
   * Returns the id of the quiz that was played, so it can be played again.
   * @return the quiz id
   */
  public String getQuizId() {
    return quizId;
  }

  /**
   * Returns the name of the quiz that was played.
   * @return the quiz name
   */
  public String getQuizName() {
    return quizName;
  }

  /**
   * Returns how many questions were answered correctly.
   * @return the score
   */
  public int getScore() {
    return score;
  }

  /**
   * Returns how many questions the quiz has.
   * @return the total number of questions
   */
  public int getTotalQuestions() {
    return totalQuestions;
  }
}