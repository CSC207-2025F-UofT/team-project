package adapters.login;

/** View state for the log-in use case. */
public class LoginState {
    private String usernameError = null;
    private String passwordError = null;

    public String getUsernameError() {
        return usernameError;
    }

    public String getPasswordError() {
        return passwordError;
    }

    public void setUsernameError(String usernameError) {
        this.usernameError = usernameError;
    }

    public void setPasswordError(String passwordError) {
        this.passwordError = passwordError;
    }
}
