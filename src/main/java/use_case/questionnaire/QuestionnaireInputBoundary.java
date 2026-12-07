package use_case.questionnaire;

/**
 * Defines the operations available to the questionnaire controller.
 */
public interface QuestionnaireInputBoundary {

  /**
   * Retrieves and updates the available questionnaire options.
   */
  void reloadOptions();

  /**
   * Switches to the specified view.
   *
   * @param viewName the name of the destination view
   */
  void switchTo(String viewName);
}
