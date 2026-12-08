package use_case.forgot_password;

public interface ForgotPasswordInputBoundary {
    void switchToLoginView();
    void execute(ForgotPasswordInputData forgotPasswordInputData);
}
