package interface_adapter.withdraw_application;

import use_case.withdraw_application.WithdrawApplicationInputBoundary;
import use_case.withdraw_application.WithdrawApplicationInputData;

/**
 * The controller for the Withdraw Application Use Case.
 */
public class WithdrawApplicationController {

    private final WithdrawApplicationInputBoundary withdrawApplicationInteractor;

    /**
     * Creates the controller.
     * @param withdrawApplicationInteractor the interactor that handles the request
     */
    public WithdrawApplicationController(WithdrawApplicationInputBoundary withdrawApplicationInteractor) {
        this.withdrawApplicationInteractor = withdrawApplicationInteractor;
    }

    /**
     * Executes the Withdraw Application Use Case.
     * @param applicationId the application to withdraw
     * @param adopterId the adopter who is logged in
     */
    public void execute(String applicationId, String adopterId) {
        withdrawApplicationInteractor.execute(new WithdrawApplicationInputData(applicationId, adopterId));
    }
}
