package use_case.cancel_application;

public class CancelApplicationInteractor implements CancelApplicationInputBoundary{

    private final CancelApplicationDataAccessInterface dataAccess;
    private final CancelApplicationOutputBoundary presenter;

    public CancelApplicationInteractor(
            CancelApplicationDataAccessInterface dataAccess,
            CancelApplicationOutputBoundary presenter
    ) {
        this.dataAccess = dataAccess;
        this.presenter = presenter;
    }

    public void execute(CancelApplicationInputData inputData) {

        if (inputData == null
                || inputData.getAdopterUsername() == null
                || inputData.getAdopterUsername().isBlank()) {

            presenter.prepareFailView(
                    "Please log in to cancel an application.");
            return;
        }

        if (inputData.getApplicationID() == null
                || inputData.getApplicationID().isBlank()) {

            presenter.prepareFailView(
                    "Application ID is missing.");
            return;
        }

        try {
            dataAccess.delete(
                    inputData.getApplicationID(),
                    inputData.getAdopterUsername());

        } catch (RuntimeException e) {
            presenter.prepareFailView(
                    "Unable to cancel application.");
            return;
        }

        presenter.prepareSuccessView(
                new CancelApplicationOutputData(
                        inputData.getApplicationID()));
    }
}
