package interface_adapter.adopter_signup;

import interface_adapter.ViewManagerModel;
import interface_adapter.adopter.AdopterState;
import interface_adapter.adopter.AdopterViewModel;
import interface_adapter.adopter_login.AdopterLoginState;
import interface_adapter.adopter_login.AdopterLoginViewModel;
import interface_adapter.logged_in.LoggedInState;
import interface_adapter.logged_in.LoggedInViewModel;
import use_case.adopter_signup.AdopterSignupOutputBoundary;
import use_case.adopter_signup.AdopterSignupOutputData;

/**
 * On success: logs the new adopter in right away and goes to the logged-in screen
 * (which the app then redirects to the pet gallery).
 * On failure: shows the error on the signup screen.
 */
public class AdopterSignupPresenter implements AdopterSignupOutputBoundary {
    private final ViewManagerModel viewManagerModel;
    private final AdopterSignupViewModel signupViewModel;
    private final AdopterLoginViewModel loginViewModel;
    private final LoggedInViewModel loggedInViewModel;
    private final AdopterViewModel adopterViewModel;

    public AdopterSignupPresenter(ViewManagerModel viewManagerModel,
                                  AdopterSignupViewModel signupViewModel,
                                  AdopterLoginViewModel loginViewModel,
                                  LoggedInViewModel loggedInViewModel,
                                  AdopterViewModel adopterViewModel) {
        this.viewManagerModel = viewManagerModel;
        this.signupViewModel = signupViewModel;
        this.loginViewModel = loginViewModel;
        this.loggedInViewModel = loggedInViewModel;
        this.adopterViewModel = adopterViewModel;
    }

    @Override
    public void prepareSuccessView(AdopterSignupOutputData outputData) {
        final String username = outputData.getUsername();

        // Log the new adopter in (same states the login presenter sets).
        final LoggedInState loggedInState = loggedInViewModel.getState();
        loggedInState.setUsername(username);
        loggedInState.setRole(LoggedInState.ROLE_ADOPTER);
        loggedInViewModel.firePropertyChanged();

        final AdopterState adopterState = new AdopterState();
        adopterState.setUsername(username);
        adopterViewModel.setState(adopterState);
        adopterViewModel.firePropertyChanged();

        // Reset the login and signup forms.
        final AdopterLoginState loginState = loginViewModel.getState();
        loginState.setUsername("");
        loginState.setError(null);
        loginState.setNotice(null);
        loginViewModel.firePropertyChanged();

        final AdopterSignupState signupState = signupViewModel.getState();
        signupState.setUsername("");
        signupState.setError(null);
        signupViewModel.firePropertyChanged();

        viewManagerModel.switchTo(loggedInViewModel.getViewName());
    }

    @Override
    public void prepareFailView(String errorMessage) {
        final AdopterSignupState state = signupViewModel.getState();
        state.setError(errorMessage);
        signupViewModel.firePropertyChanged();
    }
}
