package use_case.open_world_map;

import entities.User;

/** Account lookups used to identify the passport owner when the map opens. */
public interface WorldMapUserDataAccessInterface {
    /**
     * Returns who is signed in.
     *
     * @return the signed-in username, or null when signed out
     */
    String getCurrentUsername();

    /**
     * Looks up an account by username.
     *
     * @param username the login name from the active session
     * @return the matching account, or null if it no longer exists
     */
    User get(String username);
}
