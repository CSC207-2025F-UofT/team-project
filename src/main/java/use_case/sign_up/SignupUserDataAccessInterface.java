package use_case.sign_up;

import entity.User;

/** User storage, as needed by Sign Up. */
public interface SignupUserDataAccessInterface {
  /** Returns true if an account with this username exists. */
  boolean existsByName(String username);

  /** Saves a new account. */
  void save(User user);
}
