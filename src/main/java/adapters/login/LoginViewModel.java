package adapters.login;

import adapters.ViewModel;

/** ViewModel for the Login use case. Written by {@code LoginPresenter}, read by {@code LoginView}. */
public final class LoginViewModel extends ViewModel<LoginState> {
    public static final String TITLE_LABEL = "Log in";
    public static final String USERNAME_LABEL = "Username";
    public static final String PASSWORD_LABEL = "Password";

    public static final String LOGIN_BUTTON_LABEL = "Log in";
    public static final String SIGNUP_BUTTON_LABEL = "Sign up";

    public LoginViewModel() {
        super("Log in", new LoginState());
    }
}
