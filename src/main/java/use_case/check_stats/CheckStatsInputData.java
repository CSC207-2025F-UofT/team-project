package use_case.check_stats;

/**
 * input data for the Check stats use case
 */
public class CheckStatsInputData {
    private final String username;
    public CheckStatsInputData(String username) { this.username = username; }
    public String getUsername() { return username; }
}
