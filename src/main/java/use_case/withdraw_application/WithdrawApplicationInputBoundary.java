package use_case.withdraw_application;

/**
 * The Input Boundary for the Withdraw Application Use Case.
 */
public interface WithdrawApplicationInputBoundary {

    /**
     * Withdraws one of the adopter's pending applications.
     * @param inputData the application and the adopter asking to withdraw it
     */
    void execute(WithdrawApplicationInputData inputData);
}
