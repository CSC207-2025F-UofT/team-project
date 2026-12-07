package use_case.algorithm;

import entity.user.User;

/**
 * User storage port for the algorithm use case: retrieves the logged-in
 * user's profile (for zip/country lookup).
 */
public interface AlgorithmUserDataAccessInterface {

  /**
   * Retrieves the user profile for the given username.
   *
   * @param username target user's username
   * @return the {@link User}, or {@code null} if not found
   */
  User getUser(String username);
}
