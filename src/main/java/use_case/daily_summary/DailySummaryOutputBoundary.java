package use_case.daily_summary;

/**
 * Output boundary for the daily summary use case.
 */
public interface DailySummaryOutputBoundary {

    void prepareSuccessView(DailySummaryOutputData outputData);

    void prepareFailView(String errorMessage);
}