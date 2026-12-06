package use_case.check_stats;

import entity.Player;

/**
 * DAO interface for the Check stats use case
 */
public interface CheckStatsDataAccessInterface {
    /**
     * gets the user's player object using their username
     * @param username username of the user
     * @return user's Player object
     */
    Player get(String username);
}
