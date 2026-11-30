package use_case.update_application_status;

/** Input boundary for the update application status use case. */
public interface UpdateApplicationInputBoundary {

    /** Changes the status of an application to what the admin chose. */
    void execute(UpdateApplicationInputData inputData);

    /** Goes back to the review applications view. */
    void switchToReviewApplicationView();
}
