package use_case.trip_management;

public interface CreateTripOutputBoundary {

    void prepareSuccessView(CreateTripOutputData outputData);

    void prepareFailView(String errorMessage);
}
