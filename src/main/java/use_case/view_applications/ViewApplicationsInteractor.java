package use_case.view_applications;

import java.util.List;

public class ViewApplicationsInteractor implements ViewApplicationsInputBoundary {
    private final ViewApplicationsDataAccessInterface applicationDataAccess;
    private final ViewApplicationsOutputBoundary presenter;
    public ViewApplicationsInteractor(
            ViewApplicationsDataAccessInterface applicationDataAccess,
            ViewApplicationsOutputBoundary presenter) {
        this.applicationDataAccess = applicationDataAccess;
        this.presenter = presenter;
    }

    /**
     * Retrieves all applications and passes the result to the presenter.
     */
    @Override
    public void execute() {
        final List<AdminApplicationDetails> applications;

        try {
            applications = List.copyOf(
                    applicationDataAccess.getAllApplications());
        } catch (RuntimeException e) {
            presenter.prepareFailureView(
                    "Unable to retrieve applications. Please try again.");
            return;
        }

        presenter.prepareSuccessView(applications);
    }
}

