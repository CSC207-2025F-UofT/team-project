package interface_adapter.sign_up;

/**
 * What the Sign up page show.
 */
public class SignUpState {
    private String errorMessage;

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
}