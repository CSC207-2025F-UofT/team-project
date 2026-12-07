package use_case.view_profile;

import entity.User;

/** User storage, as needed by View Profile. */
public interface ViewProfileUserDataAccessInterface {
  /** Returns the logged-in user's name, or null if nobody is logged in. */
  String getCurrentUsername();

  /** Returns the account with this username. */
  User get(String username);
}