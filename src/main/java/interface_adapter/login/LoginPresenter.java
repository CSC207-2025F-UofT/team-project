package interface_adapter.login;

import interface_adapter.ViewManagerModel;
import interface_adapter.ViewNames;
import use_case.login.LoginOutputBoundary;
import use_case.login.LoginOutputData;

/**
 * Presents login results and manages view navigation.
 */
public class LoginPresenter implements LoginOutputBoundary {
  private final LoginViewModel loginViewModel;
  private final ViewManagerModel viewManagerModel;

  public LoginPresenter(LoginViewModel loginViewModel, ViewManagerModel viewManagerModel) {
    this.loginViewModel = loginViewModel;
    this.viewManagerModel = viewManagerModel;
  }

  @Override
  public void prepareSuccessView(LoginOutputData outputData) {
    LoginState state = loginViewModel.getState();

    state.setUsername(outputData.getUsername());
    state.setSuccess(true);
    state.setErrorMessage("");

    viewManagerModel.setState(ViewNames.WELCOME);
    viewManagerModel.firePropertyChanged();

    loginViewModel.setState(state);
    loginViewModel.firePropertyChanged();

  }

  @Override
  public void prepareFailView(String error) {
    LoginState state = loginViewModel.getState();

    state.setSuccess(false);
    state.setErrorMessage(error);

    loginViewModel.setState(state);
    loginViewModel.firePropertyChanged();
  }
}
