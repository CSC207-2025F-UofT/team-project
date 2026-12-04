package use_case.daily_summary;

/**
 * Input boundary for the daily summary use case.
 */
public interface DailySummaryInputBoundary {

    /**
     * Retrieves the planned and actual nutrition
     * summary for the selected date.
     *
     * @param inputData the daily summary request
     */
    void execute(DailySummaryInputData inputData);
}