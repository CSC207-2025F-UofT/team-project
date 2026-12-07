package use_case.questionnaire;

import java.util.List;

/**
 * Contains the available clothing colors and styles for the questionnaire.
 */
public class QuestionnaireOutputData {

  private final List<String> availableTops;
  private final List<String> availableBottoms;
  private final List<String> availableStyles;

  /**
   * Creates the questionnaire output data.
   *
   * @param availableTops the available top colors
   * @param availableBottoms the available bottom colors
   * @param availableStyles the available clothing styles
   */
  public QuestionnaireOutputData(
      List<String> availableTops,
      List<String> availableBottoms,
      List<String> availableStyles) {
    this.availableTops = List.copyOf(availableTops);
    this.availableBottoms = List.copyOf(availableBottoms);
    this.availableStyles = List.copyOf(availableStyles);
  }

  public List<String> getAvailableTops() {
    return availableTops;
  }

  public List<String> getAvailableBottoms() {
    return availableBottoms;
  }

  public List<String> getAvailableStyles() {
    return availableStyles;
  }

}
