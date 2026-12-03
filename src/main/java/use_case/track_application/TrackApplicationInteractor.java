package use_case.track_application;

import entity.AdoptionApplication;

import java.util.ArrayList;
import java.util.List;

public class TrackApplicationInteractor
        implements TrackApplicationInputBoundary {

    private final TrackApplicationDataAccessInterface dao;
    private final TrackApplicationOutputBoundary presenter;

    public TrackApplicationInteractor(
            TrackApplicationDataAccessInterface dao,
            TrackApplicationOutputBoundary presenter) {
      
        this.dao = dao;
        this.presenter = presenter;
    }
  
    @Override 
    public void execute(TrackApplicationInputData inputData) {

        // validate input data
        if (inputData.getAdopterUsername() == null
                || inputData.getAdopterUsername().isBlank()) {

            presenter.prepareFailView(
                    "Please log in to view your applications.");
            return;
        }

        final String username = inputData.getAdopterUsername();
      
        try {
            // retrieve applications belonging to the adopter
            List<AdoptionApplication> applications =
                    dao.getApplicationsByAdopter(username);

            // convert applications into summaries
            List<ApplicationSummary> summaries =
                    new ArrayList<>();

            for (AdoptionApplication application : applications) {

                final ApplicationSummary summary(
                        new ApplicationSummary(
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
        catch (RuntimeException e) {
            presenter.prepareFailView(
                    "Unable to retrieve your applications.");
        }
    }
}
