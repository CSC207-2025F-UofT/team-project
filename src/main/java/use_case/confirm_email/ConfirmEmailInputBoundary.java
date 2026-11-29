package use_case.confirm_email;

public interface ConfirmEmailInputBoundary {
    void execute(ConfirmEmailInputData confirmEmailInputData);
    void resendCode();
    void cancel();
    void switchToMainView();
}
