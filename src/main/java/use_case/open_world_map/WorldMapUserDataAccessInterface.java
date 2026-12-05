package use_case.open_world_map;

import entities.User;

/** Account lookups used to identify the passport owner when the map opens. */
public interface WorldMapUserDataAccessInterface {
    /**
     * @return the signed-in username, or null when signed out
     */
    String getCurrentUsername();

    /**
     * @param username the login name from the active session
     * @return the matching account, or null if it no longer exists
     */
    User get(String username);
}
