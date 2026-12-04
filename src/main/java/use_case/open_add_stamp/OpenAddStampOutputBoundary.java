package use_case.open_add_stamp;

/**
 * Output boundary for the Open Add Stamp use case.
 */
public interface OpenAddStampOutputBoundary {

    /**
     * Shows the Add Stamp screen for the logged-in user.
     *
     * @param outputData the user's id, the country list and their passport totals
     */
    void prepareSuccessView(OpenAddStampOutputData outputData);

    /**
     * Nobody is logged in, so send the user to the login screen.
     */
    void prepareNotLoggedInView();
}