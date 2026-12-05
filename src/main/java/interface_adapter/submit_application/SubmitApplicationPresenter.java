package interface_adapter.submit_application;

import interface_adapter.ViewManagerModel;
import interface_adapter.adopter.AdopterState;
import interface_adapter.adopter.AdopterViewModel;
import interface_adapter.application_form.ApplicationFormState;
import interface_adapter.application_form.ApplicationFormViewModel;
import use_case.submit_application.SubmitApplicationOutputBoundary;
import use_case.submit_application.SubmitApplicationOutputData;
import use_case.track_application.ApplicationSummary;

import java.util.ArrayList;
import java.util.List;

public class SubmitApplicationPresenter implements SubmitApplicationOutputBoundary {
    private final ApplicationFormViewModel applicationFormViewModel;
    private final AdopterViewModel adopterViewModel;
    private final ViewManagerModel viewManagerModel;

    public SubmitApplicationPresenter(ApplicationFormViewModel applicationFormViewModel,
                                      AdopterViewModel adopterViewModel,
                                      ViewManagerModel viewManagerModel) {
        this.applicationFormViewModel = applicationFormViewModel;
        this.adopterViewModel = adopterViewModel;
        this.viewManagerModel = viewManagerModel;
    }

    @Override
    public void prepareSuccessView(SubmitApplicationOutputData outputData) {
        final AdopterState adopterState = adopterViewModel.getState();
        final List<ApplicationSummary> applications = new ArrayList<>(adopterState.getApplications());

        applications.add(new ApplicationSummary(outputData.getApplicationID(),
                outputData.getPetID(), outputData.getDate(), outputData.getStatus()));

        adopterState.setApplications(applications);
        adopterState.setMessage("Application Submitted!");
        adopterState.setError("");

        adopterViewModel.setState(adopterState);

        // Reset Application Form
        applicationFormViewModel.setState(new ApplicationFormState());
        applicationFormViewModel.firePropertyChanged();

        // Return to Adopter page
        viewManagerModel.switchTo(adopterViewModel.getViewName());
        adopterViewModel.firePropertyChanged();
    }

    @Override
    public void prepareFailView(String error) {
        final ApplicationFormState state = applicationFormViewModel.getState();

        state.setError(error);

        applicationFormViewModel.setState(state);
        applicationFormViewModel.firePropertyChanged();
    }
}
