package use_case.withdraw_application;

/**
 * The Output Boundary for the Withdraw Application Use Case.
 */
public interface WithdrawApplicationOutputBoundary {

    /**
     * Prepares the view after the application was withdrawn.
     * @param outputData the withdrawn application
     */
    void prepareSuccessView(WithdrawApplicationOutputData outputData);

    /**
     * Prepares the failure view.
     * @param errorMessage the explanation of the failure
     */
    void prepareFailView(String errorMessage);
}
