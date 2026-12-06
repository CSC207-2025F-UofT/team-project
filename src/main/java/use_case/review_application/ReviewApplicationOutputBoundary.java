package use_case.review_application;

import entity.ApplicationStatus;

/**
 * Passes teh application review result to the presenter
 */
public interface ReviewApplicationOutputBoundary {
    void prepareSuccessView(String applicationID, ApplicationStatus applicationStatus);
    void prepareFailureView(String errorMessage);
}
