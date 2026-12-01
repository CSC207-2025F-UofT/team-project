
package use_case.track_application;

import entity.AdoptionApplication;

import java.util.ArrayList;
import java.util.List;

public class TrackApplicationInteractor
        implements TrackApplicationInputBoundary {

    private final TrackApplicationDataAccessInterface dataAccess;
    private final TrackApplicationOutputBoundary presenter;

    public TrackApplicationInteractor(
            TrackApplicationDataAccessInterface dataAccess,
            TrackApplicationOutputBoundary presenter) {

        this.dataAccess = dataAccess;
        this.presenter = presenter;
    }

    @Override
    public void execute(TrackApplicationInputData inputData) {

        // Retrieve applications belonging to the adopter
        final String username = inputData.getAdopterUsername();

        final List<AdoptionApplication> applications =
                dataAccess.getApplicationsByAdopter(username);

        // Convert applications into summaries
        final List<ApplicationSummary> summaries = new ArrayList<>();

        for (AdoptionApplication application : applications) {

            final ApplicationSummary summary = new ApplicationSummary(
                    application.getApplicationID(),
                    application.getPetID(),
                    application.getDate(),
                    application.getStatus()
            );

            summaries.add(summary);
        }

        // Prepare output data
        final TrackApplicationOutputData outputData =
                new TrackApplicationOutputData(summaries);

        presenter.prepareSuccessView(outputData);
    }
}

