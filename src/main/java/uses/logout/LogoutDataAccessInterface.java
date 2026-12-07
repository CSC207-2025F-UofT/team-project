package uses.logout;

import entity.User;

/** What the logout use case needs from storage. */
public interface LogoutDataAccessInterface {
    /**
     * Saves the user, replacing any stored copy with the same username.
     *
     * @param user the user to save
     */
    void save(User user);
}
