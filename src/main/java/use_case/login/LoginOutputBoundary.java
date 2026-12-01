package use_case.login;

public interface LoginOutputBoundary {
    void switchToRegisterView();
    void prepareFailView(LoginOutputData loginOutputData);
    void prepareSuccessView();
    void switchToForgotPasswordView();
}
