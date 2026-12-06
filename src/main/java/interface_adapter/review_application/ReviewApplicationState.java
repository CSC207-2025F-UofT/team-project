package interface_adapter.review_application;

import entity.ApplicationStatus;

/**
 * Stores the result of an application review.
 */
public class ReviewApplicationState {
    private String applicationID;
    private ApplicationStatus status;
    private String error;

    public String getApplicationID() {
        return applicationID;
    }

    public void setApplicationID(String applicationID) {
        this.applicationID = applicationID;
    }

    public ApplicationStatus getStatus() {
        return status;
    }

    public void setStatus(ApplicationStatus status) {
        this.status = status;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }
}

