package use_case.leave_review;

public interface LeaveReviewOutputBoundary {
    
    void prepareSuccessView(LeaveReviewOutputData outputData);
    
    void prepareFailView(String errorMessage);
}
