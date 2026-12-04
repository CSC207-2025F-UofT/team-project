package use_case.play_quiz;

import java.util.List;

/**
 * Output data describing the question to show next.
 */
public class QuestionOutputData {
  private final String quizName;
  private final String questionText;
  private final List<String> choices;
  private final int questionNumber;
  private final int totalQuestions;

  /**
   * Creates the output data.
   * @param quizName the name of the quiz being played
   * @param questionText the text of the question to show
   * @param choices the answer choices, in display order
   * @param questionNumber the 1-based number of this question
   * @param totalQuestions how many questions the quiz has
   */
  public QuestionOutputData(String quizName, String questionText, List<String> choices,
                            int questionNumber, int totalQuestions) {
    this.quizName = quizName;
    this.questionText = questionText;
    this.choices = choices;
    this.questionNumber = questionNumber;
    this.totalQuestions = totalQuestions;
  }

  /**
   * Returns the name of the quiz being played.
   * @return the quiz name
   */
  public String getQuizName() {
    return quizName;
  }

  /**
   * Returns the text of the question to show.
   * @return the question text
   */
  public String getQuestionText() {
    return questionText;
  }

  /**
   * Returns the answer choices, in display order.
   * @return the choices
   */
  public List<String> getChoices() {
    return choices;
  }

  /**
   * Returns the 1-based number of the question being shown.
   * @return the question number
   */
  public int getQuestionNumber() {
    return questionNumber;
  }

  /**
   * Returns how many questions the quiz has.
   * @return the total number of questions
   */
  public int getTotalQuestions() {
    return totalQuestions;
  }
}