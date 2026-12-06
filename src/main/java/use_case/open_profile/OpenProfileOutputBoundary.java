package use_case.open_profile;

/** The output boundary for the Open Profile use case. */
public interface OpenProfileOutputBoundary {

    /**
     * Prepares the profile screen with the user's stats.
     *
     * @param outputData the stats
     */
    void prepareSuccessView(OpenProfileOutputData outputData);

    /**
     * Prepares the failure view for the Open Profile use case.
     *
     * @param errorMessage the explanation of the failure
     */
    void prepareFailView(String errorMessage);
}
