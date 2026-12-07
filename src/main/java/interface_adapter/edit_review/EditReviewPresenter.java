package interface_adapter.edit_review;

import interface_adapter.leave_review.LeaveReviewState;
import interface_adapter.leave_review.LeaveReviewViewModel;
import use_case.edit_review.EditReviewOutputBoundary;
import use_case.edit_review.EditReviewOutputData;

/**
 * Presenter for the edit review use case.
 * Formats the interactor's output into the edit review view model, and
 * updates the leave review view model with the tutor's new average rating.
 */
public class EditReviewPresenter implements EditReviewOutputBoundary {
    private final EditReviewViewModel editReviewViewModel;
    private final LeaveReviewViewModel leaveReviewViewModel;
    
    /**
     * Creates a presenter for the edit review use case.
     *
     * @param editReviewViewModel the view model of the edit review panel
     * @param viewModel the view model of the leave review panel,
     *                             which displays the average rating
     */
    public EditReviewPresenter(EditReviewViewModel editReviewViewModel,
                              LeaveReviewViewModel viewModel) {
        this.editReviewViewModel = editReviewViewModel;
        this.leaveReviewViewModel = viewModel;
    }
    
    @Override
    public void prepareSuccessView(EditReviewOutputData outputData) {
        final EditReviewState state = editReviewViewModel.getState();
        final LeaveReviewState leaveState = leaveReviewViewModel.getState();
        state.setRating(outputData.getRating()); 
        state.setContents(outputData.getContents());
        state.setUsernameReviewer(outputData.getUsernameReviewer());
        state.setAverageRating(outputData.getAverageRating());
        state.setErrorMessage(null);
        state.setDate(outputData.getDate());
        state.setEdited(outputData.isEdited());
        leaveState.setAverageRating(outputData.getAverageRating());
        leaveState.setErrorMessage(null);
        leaveReviewViewModel.setState(leaveState);
        leaveReviewViewModel.notifyStateChanged();
        editReviewViewModel.setState(state);
        editReviewViewModel.notifyStateChanged();
    }
    
    @Override
    public void prepareFailView(String errorMessage) {
        final EditReviewState state = editReviewViewModel.getState();
        state.setErrorMessage(errorMessage);
        editReviewViewModel.setState(state);
        editReviewViewModel.notifyStateChanged();
        
    }
}
