package use_case.get_ephemeris;

/**
 * Output Boundary for the Best Viewing Times Use Case.
 */
public interface GetEphemerisOutputBoundary {
    /**
     * Prepares the success view with the recommended viewing times.
     * @param outputData the calculated viewing times
     */
    void prepareSuccessView(GetEphemerisOutputData outputData);

    /**
     * Prepares the failure view with an error message.
     * @param errorMessage the reason the search failed
     */
    void prepareFailView(String errorMessage);
}
