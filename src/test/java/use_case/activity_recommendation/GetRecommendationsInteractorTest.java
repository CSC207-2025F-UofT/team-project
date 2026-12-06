package use_case.activity_recommendation;

import data_access.InMemoryTripDataAccessObject;
import entity.RecommendedActivity;
import entity.Trip;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.trip_management.TripGateway;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class GetRecommendationsInteractorTest {

    private TripGateway tripGateway;
    private TestPresenter presenter;

    @BeforeEach
    void setUp() {

        tripGateway =
                new InMemoryTripDataAccessObject();

        tripGateway.save(new Trip(
                "trip-1",
                "tommy",
                "Tokyo",
                LocalDate.of(2027, 1, 10),
                LocalDate.of(2027, 1, 15)
        ));

        presenter = new TestPresenter();
    }

    private RecommendedActivity activity(
            String id,
            String name,
            double rating,
            int reviews) {

        return new RecommendedActivity(
                id,
                name,
                "Tokyo, Japan",
                "Sightseeing",
                "Sample description",
                rating,
                reviews,
                ""
        );
    }

    @Test
    void successUsesTripDestination() {

        final String[] searchedDestination = {null};

        PlacesGateway gateway = destination -> {
            searchedDestination[0] = destination;

            return Collections.singletonList(
                    activity("1", "Sensoji", 4.7, 1000));
        };

        GetRecommendationsInteractor interactor =
                new GetRecommendationsInteractor(
                        tripGateway, gateway, presenter);

        interactor.execute(
                new GetRecommendationsInputData(
                        "tommy", "trip-1"));

        assertNull(presenter.error);
        assertNotNull(presenter.output);
        assertEquals(
                "Tokyo", searchedDestination[0]);
        assertEquals(
                "Tokyo",
                presenter.output.getDestination());
        assertEquals(
                1,
                presenter.output.getRecommendations().size());
    }

    @Test
    void sortsByRecommendationScore() {

        PlacesGateway gateway = destination ->
                Arrays.asList(
                        activity("1", "Low", 3.0, 10),
                        activity("2", "High", 4.9, 5000)
                );

        GetRecommendationsInteractor interactor =
                new GetRecommendationsInteractor(
                        tripGateway, gateway, presenter);

        interactor.execute(
                new GetRecommendationsInputData(
                        "tommy", "trip-1"));

        List<RecommendedActivity> results =
                presenter.output.getRecommendations();

        assertEquals("High", results.get(0).getName());
        assertEquals("Low", results.get(1).getName());
    }

    @Test
    void rejectsAnotherUsersTrip() {

        final boolean[] called = {false};

        PlacesGateway gateway = destination -> {
            called[0] = true;
            return Collections.emptyList();
        };

        GetRecommendationsInteractor interactor =
                new GetRecommendationsInteractor(
                        tripGateway, gateway, presenter);

        interactor.execute(
                new GetRecommendationsInputData(
                        "someone-else", "trip-1"));

        assertEquals(
                "You cannot access another user's trip.",
                presenter.error);
        assertFalse(called[0]);
    }

    @Test
    void rejectsMissingTrip() {

        PlacesGateway gateway =
                destination -> Collections.emptyList();

        GetRecommendationsInteractor interactor =
                new GetRecommendationsInteractor(
                        tripGateway, gateway, presenter);

        interactor.execute(
                new GetRecommendationsInputData(
                        "tommy", "missing"));

        assertEquals(
                "Trip not found.",
                presenter.error);
    }

    @Test
    void rejectsInvalidInput() {

        PlacesGateway gateway =
                destination -> Collections.emptyList();

        GetRecommendationsInteractor interactor =
                new GetRecommendationsInteractor(
                        tripGateway, gateway, presenter);

        interactor.execute(
                new GetRecommendationsInputData(
                        "", "trip-1"));

        assertEquals(
                "Invalid user or trip information.",
                presenter.error);
    }

    @Test
    void handlesApiFailure() {

        PlacesGateway gateway = destination -> {
            throw new IllegalStateException(
                    "API unavailable");
        };

        GetRecommendationsInteractor interactor =
                new GetRecommendationsInteractor(
                        tripGateway, gateway, presenter);

        interactor.execute(
                new GetRecommendationsInputData(
                        "tommy", "trip-1"));

        assertNotNull(presenter.error);
        assertNull(presenter.output);
    }

    @Test
    void handlesEmptyResults() {

        PlacesGateway gateway =
                destination -> Collections.emptyList();

        GetRecommendationsInteractor interactor =
                new GetRecommendationsInteractor(
                        tripGateway, gateway, presenter);

        interactor.execute(
                new GetRecommendationsInputData(
                        "tommy", "trip-1"));

        assertNull(presenter.error);
        assertNotNull(presenter.output);
        assertTrue(
                presenter.output.getRecommendations()
                        .isEmpty());
    }

    private static class TestPresenter
            implements GetRecommendationsOutputBoundary {

        GetRecommendationsOutputData output;
        String error;

        @Override
        public void prepareSuccessView(
                GetRecommendationsOutputData outputData) {

            output = outputData;
            error = null;
        }

        @Override
        public void prepareFailView(String message) {
            error = message;
            output = null;
        }
    }
}
