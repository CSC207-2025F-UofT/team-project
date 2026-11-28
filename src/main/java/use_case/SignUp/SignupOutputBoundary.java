package use_case.SignUp;

public interface SignupOutputBoundary {
    void prepareSuccessView(SignupOutputData outputData);
    void prepareFailView(String errorMessage);
    void switchToLoginView();

}
