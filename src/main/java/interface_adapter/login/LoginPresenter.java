package interface_adapter.login;

import interface_adapter.ViewManagerModel;
import interface_adapter.logged_in.LoggedInState;
import interface_adapter.logged_in.LoggedInViewModel;
import use_case.login.LoginOutputBoundary;
import use_case.login.LoginOutputData;

/**
 * The Presenter for the Login Use Case.
 */
public class LoginPresenter implements LoginOutputBoundary {

    private final LoginViewModel loginViewModel;
    private final LoggedInViewModel loggedInViewModel;
    private final ViewManagerModel viewManagerModel;

    public LoginPresenter(ViewManagerModel viewManagerModel,
                          LoggedInViewModel loggedInViewModel,
                          LoginViewModel loginViewModel) {
        this.viewManagerModel = viewManagerModel;
        this.loggedInViewModel = loggedInViewModel;
        this.loginViewModel = loginViewModel;
    }

    @Override
    public void prepareSuccessView(LoginOutputData response) {

        // Update the logged-in user's state.
        final LoggedInState loggedInState = loggedInViewModel.getState();

        loggedInState.setUsername(response.getUsername());

        // Restore the Spotify connection status.
        String spotifyDisplayName = response.getSpotifyDisplayName();

        loggedInState.setSpotifyConnected(
                spotifyDisplayName != null
        );

        loggedInState.setSpotifyDisplayName(
                spotifyDisplayName == null ? "" : spotifyDisplayName
        );

        // Notify the view only after ALL state updates are complete.
        loggedInViewModel.notifyStateChanged();

        // Clear everything from the LoginViewModel's state.
        this.loginViewModel.setState(new LoginState());
        this.loginViewModel.notifyStateChanged();

        // Switch to the logged-in view.
        this.viewManagerModel.setState(LoggedInViewModel.VIEW_NAME);
        this.viewManagerModel.notifyViewChanged();
    }

    @Override
    public void prepareFailView(String error) {
        final LoginState loginState = loginViewModel.getState();
        loginState.setLoginError(error);
        loginViewModel.notifyStateChanged();
    }
}
