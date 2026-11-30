package interface_adapter.add_stamp;

import interface_adapter.ViewManagerModel;
import interface_adapter.login.LoginViewModel;
import use_case.open_add_stamp.OpenAddStampOutputBoundary;
import use_case.open_add_stamp.OpenAddStampOutputData;

/**
 * Prepares the Add Stamp screen for the logged-in user and switches to it.
 */
public class OpenAddStampPresenter implements OpenAddStampOutputBoundary {
    private final AddStampViewModel addStampViewModel;
    private final ViewManagerModel viewManagerModel;

    /**
     * Creates the presenter.
     *
     * @param addStampViewModel the Add Stamp view model to fill in
     * @param viewManagerModel switches between screens
     */
    public OpenAddStampPresenter(AddStampViewModel addStampViewModel, ViewManagerModel viewManagerModel) {
        this.addStampViewModel = addStampViewModel;
        this.viewManagerModel = viewManagerModel;
    }

    @Override
    public void prepareSuccessView(OpenAddStampOutputData outputData) {
        if (outputData.getUserId() != addStampViewModel.getState().getUserId()) {
            AddStampState addStampState = new AddStampState();
            addStampState.setUserId(outputData.getUserId());
            addStampState.setCountries(outputData.getCountryNamesByCode());
            addStampState.setClearForm(true);
            addStampViewModel.setState(addStampState);
        }
        AddStampState state = addStampViewModel.getState();
        state.setPassportSummary(AddStampViewModel.passportSummary(outputData.getTotalStamps(),
                outputData.getTotalCountries()));
        addStampViewModel.notifyStateChanged();
        viewManagerModel.setState(AddStampViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();
    }

    @Override
    public void prepareNotLoggedInView() {
        viewManagerModel.setState(LoginViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();
    }
}