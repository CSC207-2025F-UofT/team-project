package use_case.withdraw_application;

import entity.Application;

/**
 * The Interactor for the Withdraw Application Use Case.
 * An adopter can withdraw one of their own applications while it is still PENDING.
 */
public class WithdrawApplicationInteractor implements WithdrawApplicationInputBoundary {

    static final String NOT_LOGGED_IN = "Please log in to withdraw an application.";
    static final String NOT_FOUND = "This application could not be found.";
    static final String NOT_YOURS = "You can only withdraw your own applications.";
    static final String NOT_SAVED = "Your application could not be withdrawn. Please try again.";

    private final WithdrawApplicationDataAccessInterface applicationDataAccess;
    private final WithdrawApplicationOutputBoundary presenter;

    /**
     * Creates the interactor.
     * @param applicationDataAccess where applications are read and saved
     * @param presenter the presenter that shows the result
     */
    public WithdrawApplicationInteractor(WithdrawApplicationDataAccessInterface applicationDataAccess,
                                         WithdrawApplicationOutputBoundary presenter) {
        this.applicationDataAccess = applicationDataAccess;
        this.presenter = presenter;
    }

    @Override
    public void execute(WithdrawApplicationInputData inputData) {
        final String adopterId = inputData.getAdopterId();
        if (adopterId == null || adopterId.isEmpty()) {
            presenter.prepareFailView(NOT_LOGGED_IN);
            return;
        }

        final Application application = applicationDataAccess.getApplicationById(inputData.getApplicationId());
        if (application == null) {
            presenter.prepareFailView(NOT_FOUND);
            return;
        }
        if (!application.getAdopterId().equals(adopterId)) {
            presenter.prepareFailView(NOT_YOURS);
            return;
        }

        try {
            // The entity decides which statuses can be withdrawn (only PENDING).
            application.withdraw();
        } catch (IllegalStateException ex) {
            presenter.prepareFailView(ex.getMessage());
            return;
        }

        try {
            applicationDataAccess.save(application);
        } catch (RuntimeException ex) {
            presenter.prepareFailView(NOT_SAVED);
            return;
        }

        presenter.prepareSuccessView(new WithdrawApplicationOutputData(application.getId(),
                application.getStatus().name()));
    }
}
