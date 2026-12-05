package use_case.view_profile;

/**
 * The input boundary for the View Profile use case.
 */
public interface ViewProfileInputBoundary {

    /**
     * Works out the stats for the user's profile.
     *
     * @param viewProfileInputData the input data
     */
    void execute(ViewProfileInputData viewProfileInputData);
}