package use_case.log_contribution;

/**
 * User DAO for Use Case 2: Log a Savings Contribution
 * implemented by {@link data_access.InMemoryUserDataAccessObject} and
 * {@link data_access.JsonFileTripDataAccessObject}. (not true yet)
 */
public interface LogContributionUserDataAccessInterface {

    /**
     * Returns username of current user
     *
     * @return username of current user
     */
    String getCurrentUsername();
}
