package use_case.confirm_email;

public interface ConfirmEmailOutputBoundary {
    void completeRegistration();
    void completeForgotPassword();
    void prepareMessage(ConfirmEmailOutputData data);
    void switchToForgotPasswordView();
    void switchToRegisterView();
}
