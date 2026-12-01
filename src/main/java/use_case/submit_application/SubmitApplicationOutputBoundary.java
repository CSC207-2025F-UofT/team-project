package use_case.submit_application;

public interface SubmitApplicationOutputBoundary {
    void prepareSuccessView(SubmitApplicationOutputData outputData);

    void prepareFailView(String error);
}
