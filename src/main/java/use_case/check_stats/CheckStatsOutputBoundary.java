package use_case.check_stats;

/**
 * output boundary for the check stats use case
 */
public interface CheckStatsOutputBoundary {
    /**
     * prepares the success view for the Check stats use case
     * @param outputData the output data
     */
    void prepareSuccessView(CheckStatsOutputData outputData);

    /**
     * Prepares the failure view for the check stats use case
     * @param errorMessage the explanation of the failure
     */
    void prepareFailView(String errorMessage);

    /**
     * switches to the welcome view
     */
    void switchToWelcomeView();
}
