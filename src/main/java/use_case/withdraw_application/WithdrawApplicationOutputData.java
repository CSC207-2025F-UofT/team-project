package use_case.withdraw_application;

/**
 * The Output Data for the Withdraw Application Use Case.
 */
public class WithdrawApplicationOutputData {

    private final String applicationId;
    private final String status;

    /**
     * Creates the output data.
     * @param applicationId the application that was withdrawn
     * @param status its new status, as a name such as "WITHDRAWN"
     */
    public WithdrawApplicationOutputData(String applicationId, String status) {
        this.applicationId = applicationId;
        this.status = status;
    }

    public String getApplicationId() {
        return applicationId;
    }

    public String getStatus() {
        return status;
    }
}
