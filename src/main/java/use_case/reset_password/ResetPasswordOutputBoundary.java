package use_case.reset_password;


public interface ResetPasswordOutputBoundary {
    void prepareMessage(ResetPasswordOutputData resetPasswordOutputData);
    void prepareSuccessView();
}
