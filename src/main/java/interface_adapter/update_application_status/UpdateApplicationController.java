package interface_adapter.update_application_status;

import entity.ApplicationStatus;
import use_case.update_application_status.UpdateApplicationInputBoundary;
import use_case.update_application_status.UpdateApplicationInputData;

/** Controller for the update application status use case. */
public class UpdateApplicationController {
    private final UpdateApplicationInputBoundary updateApplicationInteractor;

    /** Creates a controller that passes the admin's input to the interactor. */
    public UpdateApplicationController(UpdateApplicationInputBoundary updateApplicationInteractor) {
        this.updateApplicationInteractor = updateApplicationInteractor;
    }

    /** Sends the admin's chosen status and note for an application to the interactor. */
    public void execute(String applicationId, String newStatus, String adminNote) {
        final UpdateApplicationInputData inputData = new UpdateApplicationInputData(applicationId,
                toStatus(newStatus), adminNote);
        updateApplicationInteractor.execute(inputData);
    }

    private static ApplicationStatus toStatus(String status) {
        if (status == null || status.isEmpty()) {
            return null;
        }
        return ApplicationStatus.valueOf(status);
    }

    /** Goes back to the review applications view. */
    public void switchToReviewApplicationView() {
        updateApplicationInteractor.switchToReviewApplicationView();
    }
}
