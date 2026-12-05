package interface_adapter.questionnaire;

import interface_adapter.ViewManagerModel;
import use_case.questionnaire.QuestionnaireOutputBoundary;
import use_case.questionnaire.QuestionnaireOutputData;

public class QuestionnairePresenter implements QuestionnaireOutputBoundary {

    private final QuestionnaireViewModel questionnaireViewModel;
    private final ViewManagerModel viewManagerModel;

    public QuestionnairePresenter(QuestionnaireViewModel viewModel,
                                  ViewManagerModel viewManagerModel) {
        this.questionnaireViewModel = viewModel;
        this.viewManagerModel = viewManagerModel;
    }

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
