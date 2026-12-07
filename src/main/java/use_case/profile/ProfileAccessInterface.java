package use_case.profile;

import entity.user.User;

/**
 * Defines the data access operations required for profile management.
 */
public interface ProfileAccessInterface {

  User getUser(String username);

  void save(User user);
}
