package interface_adapter.account_settings;

/*
 * Follows the ViewModel listener pattern from the CSC207 ca-login example:
 * https://github.com/annie-yts/ca-login
 */

/**
 * Listens for changes to the Account Settings screen's state.
 */
public interface AccountSettingsViewModelListener {

    /**
     * The account settings state was updated.
     */
    void stateChanged();
}