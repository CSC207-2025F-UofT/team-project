package interface_adapter.login;

import interface_adapter.ViewManagerModel;
import use_case.login.LoginOutputBoundary;
import use_case.login.LoginOutputData;

/**
 * The Presenter for the Login Use Case.
 */
public class LoginPresenter implements LoginOutputBoundary {

    private final ViewManagerModel viewManagerModel;
    private final LoginViewModel loginViewModel;
    private final String nextViewName;

    /**
     * Creates the presenter.
     * @param nextViewName the name of the view to switch to after a successful login
     */
    public LoginPresenter(ViewManagerModel viewManagerModel,
                          LoginViewModel loginViewModel,
                          String nextViewName) {
        this.viewManagerModel = viewManagerModel;
        this.loginViewModel = loginViewModel;
        this.nextViewName = nextViewName;
    }

    @Override
    public void prepareSuccessView(LoginOutputData outputData) {
        // Clear the typed username and password so they are gone if the login view is shown again.
        loginViewModel.setState(new LoginState());
        loginViewModel.notifyStateChanged();

        viewManagerModel.setState(nextViewName);
        viewManagerModel.notifyViewChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        final LoginState loginState = loginViewModel.getState();
        loginState.setLoginError(errorMessage);
        loginViewModel.notifyStateChanged();
    }
}
