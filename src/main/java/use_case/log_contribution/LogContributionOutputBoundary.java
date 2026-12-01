package use_case.log_contribution;

import java.util.List;

/**
 * Output boundary for Use Case 2: Log a Contribution
 * Implemented by {@link interface_adapter.log_contribution.LogContributionPresenter}.
 */
public interface LogContributionOutputBoundary {

    /**
     * Tells the view model which trips the user is a part of
     *
     * @param trips list of trips that user is a part of
     */
    void showTrips(List<LogContributionTripOption> trips);

    /**
     * Prepares the view model when the trip has been selected
     *
     * @param outputData the {@link LogContributionOutputData} containing the updated data from the new contribution
     */
    void prepareTripView(LogContributionOutputData outputData);

    /**
     * Prepares the view model when the contribution has been validated, converted and saved
     *
     * @param outputData the {@link LogContributionOutputData} containing the updated data from the new contribution
     */
    void prepareSuccessView(LogContributionOutputData outputData);

    /**
     * Prepares the view model when the validation of the contribution fails
     *
     * @param errorMessage a user-facing message explaining why the contribution was not recorded
     */
    void prepareFailView(String errorMessage);
}
