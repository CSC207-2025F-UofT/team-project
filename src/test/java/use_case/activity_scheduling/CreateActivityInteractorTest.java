package use_case.activity_scheduling;

import data_access.InMemoryActivityDataAccessObject;
import data_access.InMemoryTripDataAccessObject;
import entity.Activity;
import entity.Trip;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.*;

public class CreateActivityInteractorTest {

    private static final String USER_ID = "user-001";
    private static final String TRIP_ID = "trip-001";

    @Test
    void testCreateActivitySuccessfully() {
        Fixture f = new Fixture();

        f.interactor.execute(input(
                USER_ID, TRIP_ID,
                LocalDate.of(2027, 1, 12)));

        assertNotNull(f.presenter.successData);
        assertNull(f.presenter.errorMessage);

        String activityId =
                f.presenter.successData.getActivityId();

        Activity saved = f.activities.findById(activityId);

        assertNotNull(saved);
        assertEquals(TRIP_ID, saved.getTripId());
        assertEquals("Visit Sensoji Temple", saved.getName());
        assertEquals(LocalTime.of(9, 0), saved.getStartTime());
    }

    @Test
    void testCannotCreateInAnotherUsersTrip() {
        Fixture f = new Fixture();

        f.interactor.execute(input(
                "user-002", TRIP_ID,
                LocalDate.of(2027, 1, 12)));

        assertEquals(
                "You cannot modify another user's trip.",
                f.presenter.errorMessage);

        assertTrue(f.activities.findByTripId(TRIP_ID).isEmpty());
    }

    @Test
    void testMissingTripRejected() {
        Fixture f = new Fixture();

        f.interactor.execute(input(
                USER_ID, "missing-trip",
                LocalDate.of(2027, 1, 12)));

        assertEquals("Trip not found.",
                f.presenter.errorMessage);
    }

    @Test
    void testDateBeforeTripRejected() {
        Fixture f = new Fixture();

        f.interactor.execute(input(
                USER_ID, TRIP_ID,
                LocalDate.of(2027, 1, 9)));

        assertEquals(
                "Activity date must be within the trip dates.",
                f.presenter.errorMessage);

        assertTrue(f.activities.findByTripId(TRIP_ID).isEmpty());
    }

    @Test
    void testDateAfterTripRejected() {
        Fixture f = new Fixture();

        f.interactor.execute(input(
                USER_ID, TRIP_ID,
                LocalDate.of(2027, 1, 16)));

        assertEquals(
                "Activity date must be within the trip dates.",
                f.presenter.errorMessage);
    }

    @Test
    void testTripBoundaryDatesAccepted() {
        Fixture f = new Fixture();

        f.interactor.execute(input(
                USER_ID, TRIP_ID,
                LocalDate.of(2027, 1, 10)));

        assertNotNull(f.presenter.successData);

        f.interactor.execute(input(
                USER_ID, TRIP_ID,
                LocalDate.of(2027, 1, 15)));

        assertEquals(2,
                f.activities.findByTripId(TRIP_ID).size());
    }

    @Test
    void testBlankActivityNameRejected() {
        Fixture f = new Fixture();

        CreateActivityInputData input =
                new CreateActivityInputData(
                        USER_ID,
                        TRIP_ID,
                        " ",
                        LocalDate.of(2027, 1, 12),
                        LocalTime.of(9, 0),
                        LocalTime.of(11, 0),
                        "Asakusa",
                        ""
                );

        f.interactor.execute(input);

        assertEquals("Activity name cannot be empty.",
                f.presenter.errorMessage);

        assertTrue(f.activities.findByTripId(TRIP_ID).isEmpty());
    }

    @Test
    void testInvalidTimeRangeRejected() {
        Fixture f = new Fixture();

        CreateActivityInputData input =
                new CreateActivityInputData(
                        USER_ID,
                        TRIP_ID,
                        "Lunch",
                        LocalDate.of(2027, 1, 12),
                        LocalTime.of(14, 0),
                        LocalTime.of(12, 0),
                        "Shibuya",
                        ""
                );

        f.interactor.execute(input);

        assertEquals(
                "End time must be after start time.",
                f.presenter.errorMessage);

        assertTrue(f.activities.findByTripId(TRIP_ID).isEmpty());
    }

    private static CreateActivityInputData input(
            String userId,
            String tripId,
            LocalDate date) {

        return new CreateActivityInputData(
                userId,
                tripId,
                "Visit Sensoji Temple",
                date,
                LocalTime.of(9, 0),
                LocalTime.of(11, 0),
                "Asakusa",
                "Explore the temple"
        );
    }

    private static class Fixture {

        final InMemoryActivityDataAccessObject activities =
                new InMemoryActivityDataAccessObject();

        final InMemoryTripDataAccessObject trips =
                new InMemoryTripDataAccessObject();

        final TestPresenter presenter =
                new TestPresenter();

        final CreateActivityInteractor interactor =
                new CreateActivityInteractor(
                        activities, trips, presenter);

        Fixture() {
            trips.save(new Trip(
                    TRIP_ID,
                    USER_ID,
                    "Tokyo",
                    LocalDate.of(2027, 1, 10),
                    LocalDate.of(2027, 1, 15)
            ));
        }
    }

    private static class TestPresenter
            implements CreateActivityOutputBoundary {

        CreateActivityOutputData successData;
        String errorMessage;

        @Override
        public void prepareSuccessView(
                CreateActivityOutputData outputData) {
            successData = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            this.errorMessage = errorMessage;
        }
    }
}
