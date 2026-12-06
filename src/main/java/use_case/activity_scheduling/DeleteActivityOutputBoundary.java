package use_case.activity_scheduling;

public interface DeleteActivityOutputBoundary {

    void prepareSuccessView(String message);

    void prepareFailView(String errorMessage);
}
