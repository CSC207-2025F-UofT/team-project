package interface_adapter.questionnaire;

import interface_adapter.ViewManagerModel;
import use_case.questionnaire.QuestionnaireOutputBoundary;
import use_case.questionnaire.QuestionnaireOutputData;

/**
 * Presents the available questionnaire options to the view model.
 */
public class QuestionnairePresenter implements QuestionnaireOutputBoundary {

  private final QuestionnaireViewModel questionnaireViewModel;
  private final ViewManagerModel viewManagerModel;

  /**
   * Creates the questionnaire presenter with its associated view models.
   *
   * @param viewModel the questionnaire view model
   * @param viewManagerModel the view manager used for screen navigation
   */
  public QuestionnairePresenter(QuestionnaireViewModel viewModel,
                                ViewManagerModel viewManagerModel) {
    this.questionnaireViewModel = viewModel;
    this.viewManagerModel = viewManagerModel;
  }

  /**
   * Updates the questionnaire state with the available clothing options.
   *
   * @param outputData the available questionnaire options
   */
  @Override
  public void presentOptions(QuestionnaireOutputData outputData) {
    QuestionnaireState state = questionnaireViewModel.getState();

    state.setAvailableTops(outputData.getAvailableTops());
    state.setAvailableBottoms(outputData.getAvailableBottoms());
    state.setAvailableStyles(outputData.getAvailableStyles());

    questionnaireViewModel.setState(state);
    questionnaireViewModel.firePropertyChanged();
  }

  @Override
  public void switchTo(String viewName) {
    viewManagerModel.setState(viewName);
    viewManagerModel.firePropertyChanged();
  }

}
