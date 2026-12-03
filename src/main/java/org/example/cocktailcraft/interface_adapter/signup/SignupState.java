package org.example.cocktailcraft.interface_adapter.signup;

public class SignupState {

    private String username = "";
    private String errorMessage = "";
    private boolean signupSuccessful;

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public boolean isSignupSuccessful() {
        return signupSuccessful;
    }

    public void setSignupSuccessful(boolean signupSuccessful) {
        this.signupSuccessful = signupSuccessful;
    }
}
