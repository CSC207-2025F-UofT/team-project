package use_case.set_profile_picture;

import entity.User;

/** User storage, as needed by Set Profile Picture. */
public interface SetProfilePictureUserDataAccessInterface {
  /** Returns the logged-in user's name, or null if nobody is logged in. */
  String getCurrentUsername();

  /** Returns the account with this username. */
  User get(String username);

  /** Saves the user, replacing the stored account with the same username. */
  void save(User user);
}
