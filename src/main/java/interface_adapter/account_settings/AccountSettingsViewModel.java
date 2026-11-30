package interface_adapter.account_settings;

import java.util.ArrayList;
import java.util.List;

/*
 * Follows the ViewModel listener pattern from the CSC207 ca-login example:
 * https://github.com/annie-yts/ca-login
 */

/**
 * The View Model for the Account Settings View.
 */
public class AccountSettingsViewModel {

    public static final String VIEW_NAME = "account settings";

    private final List<AccountSettingsViewModelListener> listeners = new ArrayList<>();

    private AccountSettingsState state = new AccountSettingsState();

    public AccountSettingsState getState() {
        return this.state;
    }

    public void setState(AccountSettingsState state) {
        this.state = state;
    }

    public void addListener(AccountSettingsViewModelListener listener) {
        listeners.add(listener);
    }

    public void notifyStateChanged() {
        for (AccountSettingsViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }
}