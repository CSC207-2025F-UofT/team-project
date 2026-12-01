package use_case.cancel_application;

public interface CancelApplicationOutputBoundary {

    void prepareSuccessView(CancelApplicationOutputData outputData);

    void prepareFailView(String error);
}
