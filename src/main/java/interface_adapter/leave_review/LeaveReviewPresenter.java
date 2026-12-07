package interface_adapter.leave_review;

import interface_adapter.edit_review.EditReviewState;
import interface_adapter.edit_review.EditReviewViewModel;
import use_case.leave_review.LeaveReviewOutputBoundary;
import use_case.leave_review.LeaveReviewOutputData;

/**
 * Presenter for the leave review use case.
 * Updates the leave review view model with the tutor's new average rating,
 * and fills the edit review view model with the new review so it can be
 * displayed and edited.
 */
public class LeaveReviewPresenter implements LeaveReviewOutputBoundary {
    private final LeaveReviewViewModel viewModel;
    private final EditReviewViewModel editReviewViewModel;
    
    /**
     * Creates a presenter for the leave review use case.
     *
     * @param viewModel the view model of the leave review panel
     * @param editReviewViewModel the view model of the edit review panel,
     *                            which displays the user's review
     */
    public LeaveReviewPresenter(LeaveReviewViewModel viewModel, 
                                EditReviewViewModel editReviewViewModel) {
        this.viewModel = viewModel;
        this.editReviewViewModel = editReviewViewModel;
    }
    
    @Override
    public void prepareSuccessView(LeaveReviewOutputData outputData) {
        final LeaveReviewState state = viewModel.getState();
        final EditReviewState editState = editReviewViewModel.getState();
        
        state.setRating(outputData.getRating()); 
        state.setContents(outputData.getContents());
        state.setAverageRating(outputData.getAverageRating());
        state.setErrorMessage(null);
        viewModel.setState(state);
        viewModel.notifyStateChanged();
        
        editState.setRating(outputData.getRating());
        editState.setContents(outputData.getContents());
        editState.setUsernameReviewer(outputData.getUsernameReviewer());
        editState.setAverageRating(outputData.getAverageRating());
        editState.setErrorMessage(null);
        editState.setDate(outputData.getDate());
        editState.setEdited(false);
        editReviewViewModel.setState(editState);
        editReviewViewModel.notifyStateChanged();
    }
    
    @Override
    public void prepareFailView(String errorMessage) {
        final LeaveReviewState state = viewModel.getState();
        state.setErrorMessage(errorMessage);
        viewModel.setState(state);
        viewModel.notifyStateChanged();
        
    }
}
