package InterfaceAdapter.JoinOrganization;

import InterfaceAdapter.ViewManagerModel;
import UseCases.JoinOrganization.JoinOrganizationOutputBoundary;

public class JoinOrganizationPresenter implements JoinOrganizationOutputBoundary{
    private final JoinOrganizationViewModel joinOrganizationViewModel;
    private final ViewManagerModel viewManagerModel;

    public JoinOrganizationPresenter(JoinOrganizationViewModel joinOrganizationViewModel, ViewManagerModel viewManagerModel) {
        this.joinOrganizationViewModel = joinOrganizationViewModel;
        this.viewManagerModel = viewManagerModel;
    }

    @Override
    public void prepareSuccessView() {
        // on success, switch to questionnaire view
        joinOrganizationViewModel.notifyStateChanged(); // TODO: replace with questionnaire view model

        viewManagerModel.setState(JoinOrganizationViewModel.VIEW_NAME); // TODO: replace with questionnaire view name
        viewManagerModel.notifyViewChanged();
    }

    @Override 
    public void prepareFailView(String error) {
        final JoinOrganizationState joinOrganizationState = (JoinOrganizationState) joinOrganizationViewModel.getState();
        joinOrganizationState.setJoinOrganizationError(error);
        joinOrganizationViewModel.notifyStateChanged();
        
    }
}
