package use_case.trip_management;

public interface UpdateTripOutputBoundary {

    void prepareSuccessView(String message);

    void prepareFailView(String errorMessage);
}
