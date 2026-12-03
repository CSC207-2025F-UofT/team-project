package use_case.make_new_player;

import entity.Player;

/**
 * DAO interface for the new player use case
 */
public interface NewPlayerDataAccessInterface {
    /**
     * Checks if the given username exists.
     * @param username the username to look for
     * @return true if a user with the given username exists; false otherwise
     */
    boolean existsByName(String username);

    /**
     * @param username the username to look for
     * @return the player stored at username if the username exists
     */
    Player get(String username);

    /**
     * Saves the user.
     * @param player the player to save
     */
    void save(Player player);
}
