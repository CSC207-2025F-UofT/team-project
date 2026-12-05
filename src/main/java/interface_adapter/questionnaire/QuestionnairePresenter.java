package interface_adapter.questionnaire;

import use_case.questionnaire.QuestionnaireOutputBoundary;
import use_case.questionnaire.QuestionnaireOutputData;

public class QuestionnairePresenter implements QuestionnaireOutputBoundary {


    private final QuestionnaireViewModel questionnaireViewModel;
    public QuestionnairePresenter(QuestionnaireViewModel viewModel) {
        this.questionnaireViewModel = viewModel;
    }

    public void presentOptions(QuestionnaireOutputData outputData) {
        QuestionnaireState state = questionnaireViewModel.getState();

        state.setAvailableTops(outputData.getAvailableTops());
        state.setAvailableBottoms(outputData.getAvailableBottoms());
        state.setAvailableStyles(outputData.getAvailableStyles());

        questionnaireViewModel.setState(state);
        questionnaireViewModel.firePropertyChanged();
    }
}
