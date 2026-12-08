package use_case.forgot_password;

public interface ForgotPasswordOutputBoundary {
    void switchToLoginView();
    void prepareMessage(ForgotPasswordOutputData forgotPasswordOutputData);
    void prepareSuccessView();
}
