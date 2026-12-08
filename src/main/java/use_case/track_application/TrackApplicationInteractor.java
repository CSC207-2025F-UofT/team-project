package use_case.track_application;
import java.util.List;

public class TrackApplicationInteractor implements TrackApplicationInputBoundary {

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

        if (inputData == null
                || inputData.getAdopterUsername() == null
                || inputData.getAdopterUsername().isBlank()) {

            presenter.prepareFailView(
                    "Please log in to view your applications.");
            return;
        }

        final List<ApplicationSummary> applications;

        try {
            applications = dataAccess.getApplicationsByAdopter(
                    inputData.getAdopterUsername());

        } catch (RuntimeException e) {

            presenter.prepareFailView(
                    "Unable to retrieve applications.");
            return;
        }

        presenter.prepareSuccessView(
                new TrackApplicationOutputData(applications));
    }
}
