package interface_adapter.logout;

import interface_adapter.ViewManagerModel;
import interface_adapter.logged_in.LoggedInState;
import interface_adapter.logged_in.LoggedInViewModel;
import interface_adapter.login.LoginState;
import interface_adapter.login.LoginViewModel;
import interface_adapter.search_tracks.SearchResultsState;
import interface_adapter.search_tracks.SearchResultsViewModel;
import use_case.logout.LogoutOutputBoundary;

/**
 * The Presenter for the Logout Use Case.
 */
public class LogoutPresenter implements LogoutOutputBoundary {

    private LoggedInViewModel loggedInViewModel;
    private ViewManagerModel viewManagerModel;
    private LoginViewModel loginViewModel;
    private SearchResultsViewModel searchResultsViewModel;

    public LogoutPresenter(ViewManagerModel viewManagerModel,
                          LoggedInViewModel loggedInViewModel,
                           LoginViewModel loginViewModel,
                           SearchResultsViewModel searchResultsViewModel) {
        this.viewManagerModel = viewManagerModel;
        this.loggedInViewModel = loggedInViewModel;
        this.loginViewModel = loginViewModel;
        this.searchResultsViewModel = searchResultsViewModel;
    }

    @Override
    public void prepareSuccessView() {
        loggedInViewModel.setState(new LoggedInState());
        loggedInViewModel.notifyStateChanged();

        // The next user should not see this user's search results.
        searchResultsViewModel.setState(new SearchResultsState());
        searchResultsViewModel.notifyStateChanged();

        final LoginState loginState = new LoginState();
        loginViewModel.setState(loginState);
        loginViewModel.notifyStateChanged();

        this.viewManagerModel.setState(LoginViewModel.VIEW_NAME);
        this.viewManagerModel.notifyViewChanged();
    }
}
