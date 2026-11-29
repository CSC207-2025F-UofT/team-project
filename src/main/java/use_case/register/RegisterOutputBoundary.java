package use_case.register;

public interface RegisterOutputBoundary {
    void prepareFailView(String error);
    void prepareSuccessView();
}
