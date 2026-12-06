package use_case.export_stats;

import entities.User;

/** The user data access method the Export Stats use case needs. */
public interface ExportStatsUserDataAccessInterface {

    /**
     * Returns the user with the given username.
     *
     * @param username the username to look up
     * @return the user, or null if there is none
     */
    User get(String username);
}
