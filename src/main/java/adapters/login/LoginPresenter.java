package adapters.login;

import adapters.ViewManagerModel;
import adapters.browse.BrowseState;
import adapters.browse.BrowseViewModel;
import uses.login.LoginOutputBoundary;
import uses.login.LoginOutputData;

public class LoginPresenter implements LoginOutputBoundary {
    private final LoginViewModel loginViewModel;
    private final BrowseViewModel browseViewModel;
    private ViewManagerModel viewManagerModel;

    public LoginPresenter(LoginViewModel loginViewModel, BrowseViewModel browseViewModel, ViewManagerModel viewManagerModel) {
        this.loginViewModel = loginViewModel;
        this.browseViewModel = browseViewModel;
        this.viewManagerModel = viewManagerModel;
    }

    @Override
    public void prepareSuccessView(LoginOutputData outputData) {
        BrowseState browseState = browseViewModel.getState();
        //TODO: Add browseState logic
        this.browseViewModel.firePropertyChanged();
        this.viewManagerModel.setActiveView(browseViewModel.getViewName());
        this.viewManagerModel.firePropertyChanged();
    }
    @Override
    public void prepareFailView(String error) {
        LoginState loginState = loginViewModel.getState();
        loginState.setUsernameError(error);
        loginViewModel.firePropertyChanged();
    }
}
