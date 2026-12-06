package use_case.trip_management;

public interface GetTripsOutputBoundary {

    void prepareSuccessView(GetTripsOutputData outputData);

    void prepareFailView(String errorMessage);
}
