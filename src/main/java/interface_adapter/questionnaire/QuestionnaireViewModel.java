package interface_adapter.questionnaire;

import interface_adapter.ViewModel;
import interface_adapter.ViewNames;

public class QuestionnaireViewModel extends ViewModel<QuestionnaireState> {

    public QuestionnaireViewModel() {
        super(ViewNames.QUESTIONNAIRE);
        setState(new QuestionnaireState());
    }
}