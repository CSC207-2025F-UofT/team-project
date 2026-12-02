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
            AdoptionApplication application =
                    dao.getApplication(applicationID);

            if (application == null) {
                presenter.prepareFailView(
                        "Application not found.");
                return;
            }

            if (!application.getAdopter().getUsername()
                    .equals(username)) {

                presenter.prepareFailView(
                        "You cannot remove another adopter's application.");
                return;
            }

            if (application.getStatus()
                    != ApplicationStatus.PENDING) {

                presenter.prepareFailView(
                        "Only pending applications can be removed.");
                return;
            }

            dao.delete(applicationID, username);

            presenter.prepareSuccessView(
                    new CancelApplicationOutputData(applicationID));

        }
        catch (RuntimeException e) {
            presenter.prepareFailView(
                    "Unable to remove application.");
        }
    }
}