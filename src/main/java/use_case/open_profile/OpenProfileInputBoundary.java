package use_case.open_profile;

/** The input boundary for the Open Profile use case. */
public interface OpenProfileInputBoundary {

    /**
     * Works out the stats for the user's profile.
     *
     * @param openProfileInputData the input data
     */
    void execute(OpenProfileInputData openProfileInputData);
}
