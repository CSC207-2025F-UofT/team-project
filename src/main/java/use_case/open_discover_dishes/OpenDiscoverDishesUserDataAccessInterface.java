package use_case.open_discover_dishes;

import entities.User;

/** Resolves the active login name to the account that owns the bucket list. */
public interface OpenDiscoverDishesUserDataAccessInterface {
    /**
     * Identifies the current login session.
     *
     * @return the active username, or null when signed out
     */
    String getCurrentUsername();

    /**
     * Looks up an account by login name.
     *
     * @param username login name identifying the account
     * @return the matching user, or null if the name is unknown
     */
    User get(String username);
}
