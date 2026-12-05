package use_case.view_profile;

/**
 * The output boundary for the View Profile use case.
 */
public interface ViewProfileOutputBoundary {

    /**
     * Prepares the profile screen with the user's stats.
     *
     * @param outputData the stats
     */
    void prepareSuccessView(ViewProfileOutputData outputData);

    /**
     * Prepares the failure view for the View Profile use case.
     *
     * @param errorMessage the explanation of the failure
     */
    void prepareFailView(String errorMessage);
}