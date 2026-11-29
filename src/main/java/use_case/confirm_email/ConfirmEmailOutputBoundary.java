package use_case.confirm_email;

public interface ConfirmEmailOutputBoundary {
    void prepareSuccessView();
    void prepareSuccessMessage(ConfirmEmailOutputData confirmEmailOutputData);
    void prepareFailView(ConfirmEmailOutputData confirmEmailOutputData);
    void switchToRegisterView();
}
