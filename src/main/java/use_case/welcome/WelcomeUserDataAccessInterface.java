package use_case.welcome;

import entity.user.User;

/**
 * What the welcome use case needs from user storage. UserDataAccess implements this.
 */
public interface WelcomeUserDataAccessInterface {
  User getUser(String username);
}
