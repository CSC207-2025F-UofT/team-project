package use_case.track_application;

import entity.AdoptionApplication;

import java.util.ArrayList;
import java.util.List;

public class TrackApplicationInteractor {

    private final TrackApplicationDataAccessInterface dao;
    private final TrackApplicationOutputBoundary presenter;

    public TrackApplicationInteractor(
            TrackApplicationDataAccessInterface dao,
            TrackApplicationOutputBoundary presenter
    ) {
        this.dao = dao;
        this.presenter = presenter;
    }

    public void execute(TrackApplicationInputData inputData) {

        if (inputData.getAdopterUsername() == null
                || inputData.getAdopterUsername().isBlank()) {

            presenter.prepareFailView(
                    "Please log in to view your applications.");
            return;
        }

        try {
            List<AdoptionApplication> applications =
                    dao.getApplicationsByAdopter(
                            inputData.getAdopterUsername());

            List<ApplicationSummary> summaries =
                    new ArrayList<>();

            for (AdoptionApplication application : applications) {

                summaries.add(
                        new ApplicationSummary(
                                application.getApplicationID(),
                                application.getPetID(),
                                application.getDate(),
                                application.getStatus()
                        )
                );
            }

            presenter.prepareSuccessView(
                    new TrackApplicationOutputData(summaries));

        }
        catch (RuntimeException e) {
            presenter.prepareFailView(
                    "Unable to retrieve your applications.");
        }
    }
}