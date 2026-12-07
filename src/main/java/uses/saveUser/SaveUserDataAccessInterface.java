package uses.saveUser;

import entity.User;

/** What the save-user use case needs from storage. */
public interface SaveUserDataAccessInterface {
    /**
     * Saves the user, replacing any stored copy with the same username.
     *
     * @param user the user to save
     */
    void save(User user);
}
