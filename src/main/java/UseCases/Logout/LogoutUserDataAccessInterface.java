package UseCases.Logout;

import DataAccess.UserDataAccessInterface;

public interface LogoutUserDataAccessInterface extends UserDataAccessInterface{
    /**
     * Returns the username of the current user of the application.
     */
    String getCurrentUsername();

    /**
     * Sets the username indicating who is the current user of the application.
     */
    void setCurrentUsername(String username);
}
