package use_case.questionnaire;

/**
 * Defines how questionnaire results are presented to the user.
 */
public interface QuestionnaireOutputBoundary {

  /**
   * Presents the available questionnaire options to the user.
   *
   * @param outputData the available colors and styles
   */
  void presentOptions(QuestionnaireOutputData outputData);

  /**
   * Updates the active view to the specified destination.
   *
   * @param viewName the name of the destination view
   */
  void switchTo(String viewName);
}
