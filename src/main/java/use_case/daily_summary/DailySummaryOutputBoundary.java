package use_case.daily_summary;

/**
 * Output boundary for the daily summary use case.
 */
public interface DailySummaryOutputBoundary {

    /**
     * Publishes the successful use case result.
     *
     * @param outputData the use case result
     */
    void prepareSuccessView(DailySummaryOutputData outputData);

    /**
     * Publishes an error message for an unsuccessful request.
     *
     * @param errorMessage the error message to display
     */
    void prepareFailView(String errorMessage);
}