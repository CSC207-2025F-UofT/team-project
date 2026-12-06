package use_case.edit_review;

public interface EditReviewOutputBoundary {
    
    void prepareSuccessView(EditReviewOutputData outputData);
    
    void prepareFailView(String errorMessage);
}
