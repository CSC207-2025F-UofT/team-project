package interface_adapter.questionnaire;

//import interface_adapter.ViewManagerModel;
import use_case.questionnaire.QuestionnaireInputBoundary;

public class QuestionnaireController {

//    private final ViewManagerModel viewManagerModel;
    private final QuestionnaireInputBoundary interactor;

    public QuestionnaireController(QuestionnaireInputBoundary interactor) {
        this.interactor = interactor;
    }

//    public void switchTo(String viewName) {
//        viewManagerModel.setState(viewName);
//        viewManagerModel.firePropertyChanged();
//    }

    public void switchTo(String viewName) {
        interactor.switchTo(viewName);
    }

    public void reloadOptions() {
        interactor.reloadOptions();
    }

}
