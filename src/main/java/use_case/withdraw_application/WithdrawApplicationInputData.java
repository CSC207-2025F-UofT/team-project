package use_case.withdraw_application;

/**
 * The Input Data for the Withdraw Application Use Case.
 */
public class WithdrawApplicationInputData {

    private final String applicationId;
    private final String adopterId;

    /**
     * Creates the input data.
     * @param applicationId the application to withdraw
     * @param adopterId the adopter who is logged in
     */
    public WithdrawApplicationInputData(String applicationId, String adopterId) {
        this.applicationId = applicationId;
        this.adopterId = adopterId;
    }

    public String getApplicationId() {
        return applicationId;
    }

    public String getAdopterId() {
        return adopterId;
    }
}
