package interface_adapter.login;

/**
 * Stores display data for the login page.
 */
public class LoginState {

    private String email = "";
    private String errorMessage = "";

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
}