package interface_adapter.view_results;

import java.util.ArrayList;
import java.util.List;

/**
 * Everything the View Results view displays.
 */
public class ViewResultsState {
  private String quizName = "";
  private String scoreText = "";
  private List<String[]> rows = new ArrayList<>();
  private String errorMessage = "";

  public String getQuizName() {
    return quizName;
  }

  public void setQuizName(String quizName) {
    this.quizName = quizName;
  }

  public String getScoreText() {
    return scoreText;
  }

  public void setScoreText(String scoreText) {
    this.scoreText = scoreText;
  }

  /**
   * Returns the table rows. Each is: question, your answer, correct answer, result mark.
   * @return the rows
   */
  public List<String[]> getRows() {
    return rows;
  }

  public void setRows(List<String[]> rows) {
    this.rows = rows;
  }

  public String getErrorMessage() {
    return errorMessage;
  }

  public void setErrorMessage(String errorMessage) {
    this.errorMessage = errorMessage;
  }
}