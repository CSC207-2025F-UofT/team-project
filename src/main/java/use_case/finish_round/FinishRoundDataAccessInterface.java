package use_case.finish_round;

import entity.Player;

/**
 * DAO interface for the finish round use case
 */
public interface FinishRoundDataAccessInterface {
    /**
     * saves the user
     * @param player the user to save
     */
    void save(Player player);

    /**
     * gets the user's player object using the username
     * @param username the username to lookup by
     * @return user's player object
     */
    Player get(String username);
}
