package interface_adapter.view_times;

import interface_adapter.ViewManagerModel;
import use_case.view_times.ViewTimesOutputBoundary;
import use_case.view_times.ViewTimesOutputData;

public class ViewTimesPresenter implements ViewTimesOutputBoundary {
    private final ViewTimesViewModel viewTimesViewModel;
    private final ViewManagerModel viewManagerModel;


    public ViewTimesPresenter(ViewTimesViewModel viewTimesViewModel, ViewManagerModel viewManagerModel) {
        this.viewTimesViewModel = viewTimesViewModel;
        this.viewManagerModel = viewManagerModel;


    }

    @Override
    public void prepareSuccessView(ViewTimesOutputData viewTimesOutputData) {
        final ViewTimesState state = viewTimesViewModel.getState();
        state.setDate(viewTimesOutputData.getDate());
        state.setTimes(viewTimesOutputData.getTime());
        viewTimesViewModel.notifyStateChanged();

        this.viewManagerModel.setState(viewTimesViewModel.VIEW_NAME);   // ← the fix
        this.viewManagerModel.notifyViewChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        final ViewTimesState viewTimesState = viewTimesViewModel.getState();
        viewTimesState.setErrorMessage(errorMessage);
        viewTimesViewModel.notifyStateChanged();
    }
}
