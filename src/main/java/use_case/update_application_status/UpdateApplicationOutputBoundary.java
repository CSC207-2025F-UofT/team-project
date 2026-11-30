package use_case.update_application_status;

/** Output boundary for the update application status use case. */
public interface UpdateApplicationOutputBoundary {

    /** Shows that the application was updated. */
    void prepareSuccessView(UpdateApplicationOutputData outputData);

    /** Shows why the application could not be updated. */
    void prepareFailView(String errorMessage);

    /** Switches to the review applications view. */
    void switchToReviewApplicationView();
}
