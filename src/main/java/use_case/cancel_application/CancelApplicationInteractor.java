
package use_case.cancel_application;

import entity.AdoptionApplication;
import entity.ApplicationStatus;

public class CancelApplicationInteractor
        implements CancelApplicationInputBoundary {

    private final CancelApplicationDataAccessInterface dataAccess;
    private final CancelApplicationOutputBoundary presenter;

    public CancelApplicationInteractor(
            CancelApplicationDataAccessInterface dataAccess,
            CancelApplicationOutputBoundary presenter) {

        this.dataAccess = dataAccess;
        this.presenter = presenter;
    }

    @Override
    public void execute(CancelApplicationInputData inputData) {

        // Retrieve the application
        final AdoptionApplication application =
                dataAccess.getApplication(inputData.getApplicationID());

        // Check whether the application exists
        if (application == null) {
            presenter.prepareFailView("Application not found.");
            return;
        }

        // Verify ownership
        if (!application.getAdopter().getUsername()
                .equals(inputData.getAdopterUsername())) {

            presenter.prepareFailView(
                    "You can only cancel your own applications.");
            return;
        }

        // Check application status
        if (application.getStatus() != ApplicationStatus.PENDING) {
            presenter.prepareFailView(
                    "Only pending applications can be cancelled.");
            return;
        }

        // Delete the application
        dataAccess.delete(application.getApplicationID());

        // Prepare output data
        final CancelApplicationOutputData outputData =
                new CancelApplicationOutputData(
                        application.getApplicationID()
                );

        presenter.prepareSuccessView(outputData);
    }
}

