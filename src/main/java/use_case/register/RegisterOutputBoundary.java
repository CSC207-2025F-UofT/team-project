package use_case.register;

public interface RegisterOutputBoundary {
    void prepareFailView(RegisterOutputData registerOutputData);
    void prepareSuccessView();
    void switchToLoginView();
}
