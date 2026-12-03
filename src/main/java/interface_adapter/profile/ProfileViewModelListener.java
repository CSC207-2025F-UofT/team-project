package interface_adapter.profile;

/*
 * Adapted from the CSC207 ca-login example (LoggedIn* classes):
 * https://github.com/annie-yts/ca-login
 * Changes: renamed LoggedIn to Profile for Food Passport's profile screen;
 * removed passwordChanged() (change password is on the Account Settings screen).
 */

public interface ProfileViewModelListener {

    /**
     * The profile state was updated.
     */
    void stateChanged();
}