package interface_adapter.questionnaire;

import interface_adapter.ViewModel;
import interface_adapter.ViewNames;

/**
 * Manages the state displayed by the questionnaire view.
 */
public class QuestionnaireViewModel extends ViewModel<QuestionnaireState> {

  /**
   * Initializes the questionnaire view model with a default questionnaire state.
   */
  public QuestionnaireViewModel() {
    super(ViewNames.QUESTIONNAIRE);
    setState(new QuestionnaireState());
  }
}
