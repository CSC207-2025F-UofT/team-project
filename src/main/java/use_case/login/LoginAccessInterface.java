package use_case.login;

import entity.user.User;

/**
 * Defines the data access operations required for login.
 */
public interface LoginAccessInterface {
  User getUser(String username);
}
