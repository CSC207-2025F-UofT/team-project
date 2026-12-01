package use_case.confirm_email;

public interface ConfirmEmailOutputBoundary {
    void prepareSuccessView();
    void prepareMessage(ConfirmEmailOutputData data);
    void switchToRegisterView();
}
