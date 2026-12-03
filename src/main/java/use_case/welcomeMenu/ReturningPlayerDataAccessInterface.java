package use_case.welcomeMenu;

import entity.Player;

/**
 * DAO for returning the player
 */
public interface ReturningPlayerDataAccessInterface {
    /**
     * Checks if the given username exists.
     * @param username the username to look for
     * @return the player stored at username if the username exists
     */
    Player get(String username);

    String getCurrentUsername();
}
