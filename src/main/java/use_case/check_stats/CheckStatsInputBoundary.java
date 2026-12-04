package use_case.check_stats;

/**
 * Input boundary for the Check stats use case
 */
public interface CheckStatsInputBoundary {
    /**
     * executes the Cheks stats use case
     * @param inputData the input data
     */
    void execute(CheckStatsInputData inputData);
}
