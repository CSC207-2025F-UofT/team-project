package interface_adapter.track_application;

import interface_adapter.adopter.AdopterState;
import interface_adapter.adopter.AdopterViewModel;
import use_case.track_application.TrackApplicationOutputBoundary;
import use_case.track_application.TrackApplicationOutputData;

public class TrackApplicationPresenter implements TrackApplicationOutputBoundary {

    private final AdopterViewModel adopterViewModel;

    public TrackApplicationPresenter(AdopterViewModel adopterViewModel) {
        this.adopterViewModel = adopterViewModel;
    }

    @Override
    public void prepareSuccessView(TrackApplicationOutputData outputData) {
        final AdopterState state = adopterViewModel.getState();

        state.setApplications(outputData.getApplications());
        state.setError("");

        adopterViewModel.setState(state);
        adopterViewModel.firePropertyChanged();
    }

    @Override
    public void prepareFailView(String error) {
        final AdopterState state = adopterViewModel.getState();

        state.setError(error);
        state.setMessage("");

        adopterViewModel.setState(state);
        adopterViewModel.firePropertyChanged();
    }
}
