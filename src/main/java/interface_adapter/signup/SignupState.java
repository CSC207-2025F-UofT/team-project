package interface_adapter.signup;

/**
 * Stores registration feedback for the view.
 * Passwords are not stored in this state.
 */
public class SignupState {
    private String errorMessage = "";

    /**
     * Returns the registration error message.
     *
     * @return the error message, or an empty string
     */
    public String getErrorMessage() {
        return errorMessage;
    }

    /**
     * Updates the registration error message.
     *
     * @param errorMessage the message to display
     */
    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage == null ? "" : errorMessage;
    }
}