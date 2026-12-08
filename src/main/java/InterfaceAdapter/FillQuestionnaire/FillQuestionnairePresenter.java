package InterfaceAdapter.FillQuestionnaire;

import java.util.ArrayList;
import java.util.List;

import InterfaceAdapter.ViewModelListener;
import InterfaceAdapter.ViewManagerModel;
import InterfaceAdapter.Homepage.HomepageViewModel;
import InterfaceAdapter.JoinOrganization.JoinOrganizationState;
import InterfaceAdapter.Login.LoginViewModel;
import UseCases.FillQuestionnaire.FillQuestionnaireOutputBoundary;


public class FillQuestionnairePresenter implements FillQuestionnaireOutputBoundary{
    private final FillQuestionnaireViewModel fillQuestionnaireViewModel;
    private final HomepageViewModel homepageViewModel;
    private final ViewManagerModel viewManagerModel;

    public FillQuestionnairePresenter(ViewManagerModel viewManagerModel, FillQuestionnaireViewModel fillQuestionnaireViewModel,
        HomepageViewModel homepageViewModel) {
        this.viewManagerModel = viewManagerModel;
        this.fillQuestionnaireViewModel = fillQuestionnaireViewModel;
        this.homepageViewModel = homepageViewModel;
    }

    @Override 
    public void prepareSuccessView() {
        // on success, switch to homepage view
        homepageViewModel.notifyStateChanged();

        viewManagerModel.setState(HomepageViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();
    }

    @Override 
    public void prepareFailView(String error) {
        final FillQuestionnaireState fillQuestionnaireState = (FillQuestionnaireState) fillQuestionnaireViewModel.getState();
        fillQuestionnaireState.setJoinOrganizationError(error);
        fillQuestionnaireViewModel.notifyStateChanged();
        
    }
    
}
