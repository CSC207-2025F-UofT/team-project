package use_case.review_application;

import entity.ApplicationStatus;

/**
 * Handles the approval or rejection of an adoption application.
 */
public class ReviewApplicationInteractor implements ReviewApplicationInputBoundary {
    private final ReviewApplicationDataAccessInterface applicationDataAccess;
    private final ReviewApplicationOutputBoundary presenter;

    public ReviewApplicationInteractor(
            ReviewApplicationDataAccessInterface applicationDataAccess,
            ReviewApplicationOutputBoundary presenter) {
        this.applicationDataAccess = applicationDataAccess;
        this.presenter = presenter;
    }

    @Override
    public void execute(String applicationID, ApplicationStatus decision) {

        // Validate the application ID.
        if (applicationID == null || applicationID.isBlank()) {
            presenter.prepareFailureView("Invalid application ID.");
            return;
        }

        // only approval and rejection are valid review decisions.
        if (decision != ApplicationStatus.APPROVED
                && decision != ApplicationStatus.REJECTED) {
            presenter.prepareFailureView("Invalid review decision.");
            return;
        }
        final boolean updated;

        try {
            updated = applicationDataAccess.updatePendingStatus(applicationID, decision);
        } catch (RuntimeException e) {
            presenter.prepareFailureView(
                    "Unable to confirm teh review result. Please refresh.");
            return;
        }
        if (updated) {
            presenter.prepareSuccessView(applicationID, decision);
        } else {
            presenter.prepareFailureView(
                    "Application was not found or is no longer pending."
            );
        }
    }
}
