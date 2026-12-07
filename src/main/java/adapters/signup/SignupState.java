package adapters.signup;

/**
 * The state for the Signup View Model.
 */
public class SignupState {
    private String usernameError;
    private String passwordError;
    private String repeatPasswordError;

    public String getUsernameError() {
        return usernameError;
    }

    public String getPasswordError() {
        return passwordError;
    }

    public String getRepeatPasswordError() {
        return repeatPasswordError;
    }

    public void setUsernameError(String usernameError) {
        this.usernameError = usernameError;
    }

    public void setPasswordError(String passwordError) {
        this.passwordError = passwordError;
    }

    public void setRepeatPasswordError(String repeatPasswordError) {
        this.repeatPasswordError = repeatPasswordError;
    }
}
