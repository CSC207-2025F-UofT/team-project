package use_case.activity_scheduling;

public interface UpdateActivityOutputBoundary {

    void prepareSuccessView(String message);

    void prepareFailView(String errorMessage);
}
