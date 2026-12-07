package use_case.algorithm;

import entity.user.User;

/**
 * What the algorithm needs from user storage: the logged-in user's profile (for their zip code).
 */
public interface AlgorithmUserDataAccessInterface {
  User getUser(String username);
}
