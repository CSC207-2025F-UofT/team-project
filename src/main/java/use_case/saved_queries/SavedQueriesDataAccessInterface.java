package use_case.saved_queries;

import entity.EphemerisData;
import java.util.List;

/**
 * Provides access to saved observations for the authenticated account.
 */
public interface SavedQueriesDataAccessInterface {

    /**
     * Gets the currently logged-in username.
     * @return The current username, or null if no user is logged in.
     */
    String getCurrentUsername();

    /**
     * Gets the saved observations of the current account.
     * @param username The username of the logged-in account.
     * @return The list of saved observations.
     */
    List<EphemerisData> getSavedQueries(String username);
}