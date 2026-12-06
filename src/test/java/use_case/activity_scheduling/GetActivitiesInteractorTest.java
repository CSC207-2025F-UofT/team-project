package use_case.activity_scheduling;

import data_access.InMemoryActivityDataAccessObject;
import data_access.InMemoryTripDataAccessObject;
import entity.Activity;
import entity.Trip;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.*;

public class GetActivitiesInteractorTest {

    private static final String USER_ID = "user-001";
    private static final String TRIP_ID = "trip-001";

    @Test
    void testGetActivitiesForOwnTrip() {
        Fixture f = new Fixture();

        f.activities.save(createActivity(
                "a1", TRIP_ID, 10, 9));

        f.activities.save(createActivity(
                "a2", TRIP_ID, 11, 12));

        f.activities.save(createActivity(
                "a3", "trip-002", 12, 10));

        f.interactor.execute(
                new GetActivitiesInputData(USER_ID, TRIP_ID));

        assertNotNull(f.presenter.successData);
        assertNull(f.presenter.errorMessage);

        assertEquals(2,
                f.presenter.successData.getActivities().size());

        assertTrue(
                f.presenter.successData.getActivities()
                        .stream()
                        .allMatch(activity ->
                                TRIP_ID.equals(activity.getTripId()))
        );
    }

    @Test
    void testActivitiesSortedByDateAndTime() {
        Fixture f = new Fixture();

        f.activities.save(createActivity(
                "a3", TRIP_ID, 12, 10));

        f.activities.save(createActivity(
                "a2", TRIP_ID, 10, 14));

        f.activities.save(createActivity(
                "a1", TRIP_ID, 10, 9));

        f.interactor.execute(
                new GetActivitiesInputData(USER_ID, TRIP_ID));

        assertEquals("a1",
                f.presenter.successData
                        .getActivities().get(0).getActivityId());

        assertEquals("a2",
                f.presenter.successData
                        .getActivities().get(1).getActivityId());

        assertEquals("a3",
                f.presenter.successData
                        .getActivities().get(2).getActivityId());
    }

    @Test
    void testEmptyTripReturnsEmptyList() {
        Fixture f = new Fixture();

        f.interactor.execute(
                new GetActivitiesInputData(USER_ID, TRIP_ID));

        assertNotNull(f.presenter.successData);
        assertTrue(
                f.presenter.successData.getActivities().isEmpty());
    }

    @Test
    void testCannotAccessAnotherUsersTrip() {
        Fixture f = new Fixture();

        f.interactor.execute(
                new GetActivitiesInputData("user-002", TRIP_ID));

        assertNull(f.presenter.successData);

        assertEquals(
                "You cannot access another user's trip.",
                f.presenter.errorMessage);
    }

    @Test
    void testMissingTripRejected() {
        Fixture f = new Fixture();

        f.interactor.execute(
                new GetActivitiesInputData(
                        USER_ID, "missing-trip"));

        assertNull(f.presenter.successData);
        assertEquals("Trip not found.",
                f.presenter.errorMessage);
    }

    @Test
    void testInvalidInputRejected() {
        Fixture f = new Fixture();

        f.interactor.execute(
                new GetActivitiesInputData("", TRIP_ID));

        assertNull(f.presenter.successData);

        assertEquals(
                "Invalid user or trip information.",
                f.presenter.errorMessage);
    }

    private static Activity createActivity(
            String id,
            String tripId,
            int day,
            int hour) {

        return new Activity(
                id,
                tripId,
                "Activity " + id,
                LocalDate.of(2027, 1, day),
                LocalTime.of(hour, 0),
                LocalTime.of(hour + 1, 0),
                "Tokyo",
                "Test description"
        );
    }

    private static class Fixture {

        final InMemoryActivityDataAccessObject activities =
                new InMemoryActivityDataAccessObject();

        final InMemoryTripDataAccessObject trips =
                new InMemoryTripDataAccessObject();

        final TestPresenter presenter =
                new TestPresenter();

        final GetActivitiesInteractor interactor =
                new GetActivitiesInteractor(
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
            implements GetActivitiesOutputBoundary {

        GetActivitiesOutputData successData;
        String errorMessage;

        @Override
        public void prepareSuccessView(
                GetActivitiesOutputData outputData) {
            successData = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            this.errorMessage = errorMessage;
        }
    }
}
