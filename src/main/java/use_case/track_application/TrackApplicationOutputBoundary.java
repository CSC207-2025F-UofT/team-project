package use_case.track_application;

public interface TrackApplicationOutputBoundary {

    void prepareSuccessView(TrackApplicationOutputData outputData);

    void prepareFailView(String error);
}
