package use_case.trip_management;

public interface DeleteTripOutputBoundary {

    void prepareSuccessView(String message);

    void prepareFailView(String errorMessage);
}
