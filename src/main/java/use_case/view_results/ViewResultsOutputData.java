package use_case.view_results;

import java.util.List;

/**
 * Output data for the View Results use case.
 */
public class ViewResultsOutputData {

  /**
   * The result of one question.
   */
  public static class Row {
    private final String questionText;
    private final String yourAnswer;
    private final String correctAnswer;
    private final boolean correct;

    public Row(String questionText, String yourAnswer, String correctAnswer, boolean correct) {
      this.questionText = questionText;
      this.yourAnswer = yourAnswer;
      this.correctAnswer = correctAnswer;
      this.correct = correct;
    }

    public String getQuestionText() {
      return questionText;
    }

    public String getYourAnswer() {
      return yourAnswer;
    }

    public String getCorrectAnswer() {
      return correctAnswer;
    }

    public boolean isCorrect() {
      return correct;
    }
  }

  private final String quizName;
  private final int score;
  private final int totalQuestions;
  private final List<Row> rows;

  public ViewResultsOutputData(String quizName, int score, int totalQuestions, List<Row> rows) {
    this.quizName = quizName;
    this.score = score;
    this.totalQuestions = totalQuestions;
    this.rows = List.copyOf(rows);
  }

  public String getQuizName() {
    return quizName;
  }

  public int getScore() {
    return score;
  }

  public int getTotalQuestions() {
    return totalQuestions;
  }

  public List<Row> getRows() {
    return rows;
  }
}