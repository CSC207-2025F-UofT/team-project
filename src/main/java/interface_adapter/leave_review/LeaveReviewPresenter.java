package interface_adapter.leave_review;

import use_case.leave_review.LeaveReviewOutputBoundary;
import use_case.leave_review.LeaveReviewOutputData;

public class LeaveReviewPresenter implements LeaveReviewOutputBoundary {
    private final LeaveReviewViewModel viewModel;
    
    public LeaveReviewPresenter(LeaveReviewViewModel viewModel) {
        this.viewModel = viewModel;
    }
    
    @Override
    public void prepareSuccessView(LeaveReviewOutputData outputData) {
        final LeaveReviewState state = viewModel.getState();
        state.setRating(outputData.getRating()); 
        state.setContents(outputData.getContents());
        state.setAverageRating(outputData.getAverageRating());
        state.setErrorMessage(null);
        viewModel.setState(state);
        viewModel.notifyStateChanged();
    }
    
    @Override
    public void prepareFailView(String errorMessage) {
        final LeaveReviewState state = viewModel.getState();
        state.setErrorMessage(errorMessage);
        viewModel.setState(state);
        viewModel.notifyStateChanged();
        
    }
}
