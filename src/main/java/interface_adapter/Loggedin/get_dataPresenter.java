package interface_adapter.Loggedin;

import ViewManager.ViewManagerModel;
import ViewManager.ViewManagerModelListener;
import use_case.get_data.get_dataOutputBoundary;
import use_case.get_data.get_dataOutputData;
import view.LoggedinView;

/**
 * The Presenter for the get_data Use Case.
 */
public class get_dataPresenter implements get_dataOutputBoundary {

    private final LoggedinViewModel loggedinViewModel;
    private final ViewManagerModel viewManagerModel;

    public get_dataPresenter(LoggedinViewModel loggedinViewModel, ViewManagerModel viewManagerModel) {
        this.loggedinViewModel = loggedinViewModel;
        this.viewManagerModel = viewManagerModel;
    }

    @Override
    public void prepareSuccessView(get_dataOutputData outputData) {
        final LoggedinState state = loggedinViewModel.getState();
        state.setEntries(outputData.getEntries());
        state.setDataLoaded(true);
        state.setDataError("");
        loggedinViewModel.notifyStateChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        final LoggedinState state = loggedinViewModel.getState();
        state.setDataError(errorMessage == null ? "Failed to load data." : errorMessage);
        loggedinViewModel.notifyStateChanged();
    }

    @Override
    public void switchToUserViewGraphView() {
        viewManagerModel.setState(LoggedinViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();
    }
}
