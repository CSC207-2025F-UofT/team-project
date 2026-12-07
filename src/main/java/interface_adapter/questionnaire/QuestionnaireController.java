package interface_adapter.questionnaire;

import use_case.questionnaire.QuestionnaireInputBoundary;

/**
 * Handles questionnaire requests and delegates them to the interactor.
 */
public class QuestionnaireController {

  private final QuestionnaireInputBoundary interactor;

  /**
   * Creates the questionnaire controller with its associated interactor.
   *
   * @param interactor the questionnaire input boundary
   */
  public QuestionnaireController(QuestionnaireInputBoundary interactor) {
    this.interactor = interactor;
  }

  /**
   * Requests navigation to the specified view.
   *
   * @param viewName the name of the destination view
   */
  public void switchTo(String viewName) {
    interactor.switchTo(viewName);
  }

  /**
   * Requests an update of the available questionnaire options.
   */
  public void reloadOptions() {
    interactor.reloadOptions();
  }

}
