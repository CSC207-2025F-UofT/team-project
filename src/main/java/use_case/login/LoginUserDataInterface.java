package use_case.login;

import entity.User;

/**
 * Data Access Interface to be implemented by Data Access
 * following CA protocols!
 */
public interface LoginUserDataInterface {

    boolean usernameExists(String username);

    User getUser(String username);

    void setCurrentUsername(String username);
}
