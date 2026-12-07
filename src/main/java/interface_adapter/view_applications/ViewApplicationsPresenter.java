package interface_adapter.view_applications;

import use_case.view_applications.AdminApplicationDetails;
import use_case.view_applications.ViewApplicationsOutputBoundary;

import java.util.Collections;
import java.util.List;

/**
 * Updates the view model with the application retrieval result.
 */
public class ViewApplicationsPresenter
        implements ViewApplicationsOutputBoundary {

    private final ViewApplicationsViewModel viewModel;

    public ViewApplicationsPresenter(ViewApplicationsViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(
            List<AdminApplicationDetails> applications) {

        final ViewApplicationsState state = viewModel.getState();
        state.setApplications(applications);
        state.setError(null);
        viewModel.firePropertyChanged();
    }

    @Override
    public void prepareFailureView(String errorMessage) {
        final ViewApplicationsState state = viewModel.getState();
        state.setApplications(Collections.emptyList());
        state.setError(errorMessage);
        viewModel.firePropertyChanged();
    }
}