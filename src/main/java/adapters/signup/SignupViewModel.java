package adapters.signup;

import adapters.ViewModel;

/**
 * ViewModel for the Signup use case.
 *
 * <p>Pure state container. Written by {@code SignupPresenter}, read by {@code SignupView}.
 * Contains no business logic, no I/O, and no framework imports.
 *
 * <p>Named package {@code adapters} because the ViewModel is a data structure
 * belonging to the Interface Adapters layer.
 */
public final class SignupViewModel extends ViewModel<SignupState> {
    public static final String TITLE_LABEL = "Sign up";
    public static final String USERNAME_LABEL = "Username";
    public static final String PASSWORD_LABEL = "Password";
    public static final String REPEAT_PASSWORD_LABEL = "Repeat password";

    public static final String SIGNUP_BUTTON_LABEL = "Sign up";
    public static final String LOGIN_BUTTON_LABEL = "Log in";

    public SignupViewModel() {
        super("Sign up", new SignupState());
    }
}
