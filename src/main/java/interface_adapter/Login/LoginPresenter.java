package interface_adapter.Login;

import ViewManager.ViewManagerModel;
import interface_adapter.Loggedin.LoggedinState;
import interface_adapter.Loggedin.LoggedinViewModel;
import interface_adapter.Signup.SignupViewModel;
import interface_adapter.researcher_data_fetch.ResearcherDataFetchState;
import interface_adapter.researcher_data_fetch.ResearcherDataFetchViewModel;
import use_case.login.LoginOutputBoundary;
import use_case.login.LoginOutputData;

/**
 * The Presenter for the Login Use Case.
 */
public class LoginPresenter implements LoginOutputBoundary {

    private final ViewManagerModel viewManagerModel;
    private final LoginViewModel loginViewModel;
    private final LoggedinViewModel loggedinViewModel;
    private final ResearcherDataFetchViewModel dataFetchViewModel;

    public LoginPresenter(ViewManagerModel viewManagerModel,
                          LoginViewModel loginViewModel,
                          LoggedinViewModel loggedinViewModel,
                          ResearcherDataFetchViewModel dataFetchViewModel) {
        this.viewManagerModel = viewManagerModel;
        this.loginViewModel = loginViewModel;
        this.loggedinViewModel = loggedinViewModel;
        this.dataFetchViewModel = dataFetchViewModel;
    }

    @Override
    public void prepareSuccessView(LoginOutputData outputData) {
        // Hand the logged-in user to the Logged-in View.
        final LoggedinState loggedinState = new LoggedinState();
        loggedinState.setUsername(outputData.getUsername());
        loggedinState.setRole(outputData.getRole());
        loggedinViewModel.setState(loggedinState);
        loggedinViewModel.notifyStateChanged();

        // Clear the login form.
        loginViewModel.setState(new LoginState());
        loginViewModel.notifyStateChanged();

        if("Researcher".equalsIgnoreCase(outputData.getRole())){
            dataFetchViewModel.setState(new ResearcherDataFetchState());
            dataFetchViewModel.notifyStateChanged();
            viewManagerModel.setState(ResearcherDataFetchViewModel.VIEW_NAME);
        }
        else{
            viewManagerModel.setState(LoggedinViewModel.VIEW_NAME);
        }
        viewManagerModel.notifyViewChanged();

    }

    @Override
    public void prepareFailView(String errorMessage) {
        final LoginState loginState = loginViewModel.getState();
        loginState.setWelcomeMessage("");
        loginState.setLoginError(errorMessage);
        loginViewModel.notifyStateChanged();
    }

    @Override
    public void switchToSignupView() {
        viewManagerModel.setState(SignupViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();
    }
}
