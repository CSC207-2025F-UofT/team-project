package interface_adapter.cancel_application;

import interface_adapter.adopter.AdopterState;
import interface_adapter.adopter.AdopterViewModel;
import use_case.cancel_application.CancelApplicationOutputBoundary;
import use_case.cancel_application.CancelApplicationOutputData;
import use_case.track_application.ApplicationSummary;

import java.util.ArrayList;
import java.util.List;

public class CancelApplicationPresenter implements CancelApplicationOutputBoundary {

    private final AdopterViewModel adopterViewModel;

    public CancelApplicationPresenter(AdopterViewModel adopterViewModel) {
        this.adopterViewModel = adopterViewModel;
    }

    @Override
    public void prepareSuccessView(CancelApplicationOutputData outputData) {
        final AdopterState state = adopterViewModel.getState();
        final List<ApplicationSummary> applications = new ArrayList<>(state.getApplications());

        applications.removeIf(application -> application.getApplicationID()
                .equals(outputData.getApplicationID()));

        state.setApplications(applications);
        state.setMessage("Application Cancelled");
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
