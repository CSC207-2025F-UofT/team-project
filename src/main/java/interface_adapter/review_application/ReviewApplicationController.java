package interface_adapter.review_application;

import entity.ApplicationStatus;
import use_case.review_application.ReviewApplicationInputBoundary;

/**
 * Handles admin requests to approve or reject applications.
 */
public class ReviewApplicationController {
    private final ReviewApplicationInputBoundary reviewApplicationUseCase;

    public ReviewApplicationController(ReviewApplicationInputBoundary reviewApplicationUseCase) {
        this.reviewApplicationUseCase = reviewApplicationUseCase;
    }

    public void reviewApplication(String applicationID, ApplicationStatus decision) {
        reviewApplicationUseCase.execute(applicationID, decision);
    }
}
