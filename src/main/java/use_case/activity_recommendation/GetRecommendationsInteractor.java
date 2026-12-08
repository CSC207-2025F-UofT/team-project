package use_case.activity_recommendation;

import entity.RecommendedActivity;
import entity.Trip;
import use_case.trip_management.TripGateway;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class GetRecommendationsInteractor
        implements GetRecommendationsInputBoundary {

    private final TripGateway tripGateway;
    private final PlacesGateway placesGateway;
    private final GetRecommendationsOutputBoundary presenter;

    public GetRecommendationsInteractor(
            TripGateway tripGateway,
            PlacesGateway placesGateway,
            GetRecommendationsOutputBoundary presenter) {

        this.tripGateway = tripGateway;
        this.placesGateway = placesGateway;
        this.presenter = presenter;
    }

    @Override
    public void execute(
            GetRecommendationsInputData inputData) {

        if (inputData == null
                || inputData.getUserId() == null
                || inputData.getUserId().trim().isEmpty()
                || inputData.getTripId() == null
                || inputData.getTripId().trim().isEmpty()) {

            presenter.prepareFailView(
                    "Invalid user or trip information.");
            return;
        }

        Trip trip;

        try {
            trip = tripGateway.findById(
                    inputData.getTripId());
        } catch (RuntimeException e) {
            presenter.prepareFailView(
                    "Unable to load trip.");
            return;
        }

        if (trip == null) {
            presenter.prepareFailView(
                    "Trip not found.");
            return;
        }

        // Check ownership before requesting the API.
        if (!trip.getUserId().equals(
                inputData.getUserId())) {

            presenter.prepareFailView(
                    "You cannot access another user's trip.");
            return;
        }

        String destination = trip.getDestination();

        if (destination == null
                || destination.trim().isEmpty()) {

            presenter.prepareFailView(
                    "Trip has no destination.");
            return;
        }

        try {
            List<RecommendedActivity> results =
                    placesGateway.searchActivities(
                            destination.trim(),
                            inputData.getSearchTerm());

            if (results == null) {
                presenter.prepareFailView(
                        "Recommendation service returned no data.");
                return;
            }

            List<RecommendedActivity> sorted =
                    new ArrayList<>(results);

            sorted.sort(
                    Comparator.comparingInt(
                                    RecommendedActivity
                                            ::getRecommendationScore)
                            .reversed()
                            .thenComparing(
                                    RecommendedActivity::getName));

            presenter.prepareSuccessView(
                    new GetRecommendationsOutputData(
                            destination.trim(),
                            sorted));


        } catch (RuntimeException e) {

            System.err.println(
                    "Activity Recommendations API Error:");

            e.printStackTrace();

            presenter.prepareFailView(
                    "Unable to load activity recommendations: "
                            + e.getMessage());
        }

    }
}
