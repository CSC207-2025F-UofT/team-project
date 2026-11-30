package use_case.sign_up;

import entity.StudentTaskUser;

/**
 * The user-storage operations required by Sign Up.
 * Sign Up and Login must use the same user store and username matching rules.
 */
public interface SignUpUserDataAccessInterface {

    /**
     * Checks whether the username is already registered.
     * @param username the submitted username
     * @return true if a matching user exists
     */
    boolean existsByUsername(String username);

    /**
     * Saves the new user and the next available user ID together.
     * This operation must prevent duplicate usernames and user IDs.
     * A persistent implementation returns true only after both values are saved.
     * If registration fails, no partial account may be left in storage.
     *
     * @param user the newly created student user
     * @param nextUniqueId the next user ID from the shared factory
     * @return true if registration was saved successfully, false otherwise
     */
    boolean saveUser(StudentTaskUser user, int nextUniqueId);
}
