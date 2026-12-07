package interface_adapter.review_application;

import entity.ApplicationStatus;
import use_case.review_application.ReviewApplicationOutputBoundary;

/**
 * Updates the view model after an application review
 */
public class ReviewApplicationPresenter implements ReviewApplicationOutputBoundary{
    private final ReviewApplicationViewModel viewModel;

    public ReviewApplicationPresenter(ReviewApplicationViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(String applicationID, ApplicationStatus decision){
        final ReviewApplicationState state = viewModel.getState();

        state.setApplicationID(applicationID);
        state.setStatus(decision);
        state.setError(null);
        viewModel.firePropertyChanged();
    }
    @Override
    public void prepareFailureView(String errorMessage){
        final ReviewApplicationState state = viewModel.getState();
        state.setApplicationID(null);
        state.setStatus(null);
        state.setError(errorMessage);
        viewModel.firePropertyChanged();
    }
}
