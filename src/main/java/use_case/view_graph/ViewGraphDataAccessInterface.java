package use_case.view_graph;

import java.util.List;

import entities.CognitiveData;

/**
 * Data access interface for the ViewGraph use case.
 */
public interface ViewGraphDataAccessInterface {
    /**
     * Returns all cognitive data entries for the given user.
     * @param username the username of the current user
     * @return the user's entries
     */
    List<CognitiveData> fetchByUsername(String username);
}
