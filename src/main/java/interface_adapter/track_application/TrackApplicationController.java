package interface_adapter.track_application;

import use_case.track_application.TrackApplicationInputBoundary;
import use_case.track_application.TrackApplicationInputData;

public class TrackApplicationController {

    private final TrackApplicationInputBoundary interactor;

    public TrackApplicationController(
            TrackApplicationInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void execute(String adopterUsername) {

        final TrackApplicationInputData inputData =
                new TrackApplicationInputData(adopterUsername);

        interactor.execute(inputData);
    }
}
