package use_case.cancel_application;

import entity.AdoptionApplication;
import entity.ApplicationStatus;

public class CancelApplicationInteractor {

    private final CancelApplicationDataAccessInterface dao;
    private final CancelApplicationOutputBoundary presenter;

    public CancelApplicationInteractor(
            CancelApplicationDataAccessInterface dao,
            CancelApplicationOutputBoundary presenter
    ) {
        this.dao = dao;
        this.presenter = presenter;
    }

    public void execute(CancelApplicationInputData inputData) {

        String applicationID = inputData.getApplicationID();
        String username = inputData.getAdopterUsername();

        if (applicationID == null || applicationID.isBlank()
                || username == null || username.isBlank()) {

            presenter.prepareFailView(
                    "Invalid application information.");
            return;
        }

        try {
            // retrieve the application
            AdoptionApplication application =
                    dao.getApplication(applicationID);
                    
            // check whether the application exists
            if (application == null) {
                presenter.prepareFailView(
                        "Application not found.");
                return;
            }
            
            // verify ownership
            if (!application.getAdopter().getUsername()
                    .equals(username)) {

                presenter.prepareFailView(
                        "You cannot remove another adopter's application.");
                return;
            }
            
            // check application status
            if (application.getStatus()
                    != ApplicationStatus.PENDING) {

                presenter.prepareFailView(
                        "Only pending applications can be cancelled.");
                return;
            }
            
            // delete application
            dao.delete(applicationID);

            presenter.prepareSuccessView(
                    new CancelApplicationOutputData(applicationID));
                    
            // prepare output data
            final CancelApplicationOutputData outputData =
                new CancelApplicationOutputData(
                        application.getApplicationID()
                );

        }
        catch (RuntimeException e) {
            presenter.prepareFailView(
                    "Unable to cancel application.");
        }
    }
}
