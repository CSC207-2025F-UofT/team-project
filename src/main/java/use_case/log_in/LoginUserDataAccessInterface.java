package use_case.log_in;

import entity.User;

/** User storage, as needed by Log In. */
public interface LoginUserDataAccessInterface {
  /** Returns true if an account with this username exists. */
  boolean existsByName(String username);

  /** Returns the account with this username. */
  User get(String username);

  /** Remembers which user is logged in, for the other use cases. */
  void setCurrentUsername(String username);
}
