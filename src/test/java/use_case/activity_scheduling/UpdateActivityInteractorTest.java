package use_case.activity_scheduling;

import data_access.InMemoryActivityDataAccessObject;
import data_access.InMemoryTripDataAccessObject;
import entity.Activity;
import entity.Trip;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.*;

public class UpdateActivityInteractorTest {

    private static final String USER = "user-001";
    private static final String TRIP = "trip-001";
    private static final String ACTIVITY = "activity-001";

    @Test
    void testUpdateSuccessfully() {
        Fixture f = new Fixture();

        f.interactor.execute(input(
                USER, LocalDate.of(2027, 1, 12)));

        Activity updated = f.activities.findById(ACTIVITY);

        assertEquals("Visit Museum", updated.getName());
        assertEquals(LocalTime.of(10, 0),
                updated.getStartTime());
        assertEquals(LocalTime.of(12, 0),
                updated.getEndTime());
        assertEquals("Ueno", updated.getLocation());

        // Identity and ownership must not change.
        assertEquals(ACTIVITY, updated.getActivityId());
        assertEquals(TRIP, updated.getTripId());

        assertEquals("Activity updated successfully!",
                f.presenter.successMessage);
        assertNull(f.presenter.errorMessage);
    }

    @Test
    void testCannotUpdateAnotherUsersActivity() {
        Fixture f = new Fixture();

        f.interactor.execute(input(
                "user-002", LocalDate.of(2027, 1, 12)));

        assertEquals(
                "You cannot modify another user's trip.",
                f.presenter.errorMessage);

        assertEquals("Visit Temple",
                f.activities.findById(ACTIVITY).getName());
    }

    @Test
    void testDateOutsideTripRejected() {
        Fixture f = new Fixture();

        f.interactor.execute(input(
                USER, LocalDate.of(2027, 1, 20)));

        assertEquals(
                "Activity date must be within the trip dates.",
                f.presenter.errorMessage);

        assertEquals(LocalDate.of(2027, 1, 10),
                f.activities.findById(ACTIVITY).getDate());
    }

    @Test
    void testMissingActivityRejected() {
        Fixture f = new Fixture();

        f.interactor.execute(new UpdateActivityInputData(
                USER, "missing", "Museum",
                LocalDate.of(2027, 1, 12),
                LocalTime.of(10, 0),
                LocalTime.of(12, 0),
                "Ueno", ""
        ));

        assertEquals("Activity not found.",
                f.presenter.errorMessage);
    }

    @Test
    void testInvalidTimeDoesNotOverwrite() {
        Fixture f = new Fixture();

        f.interactor.execute(new UpdateActivityInputData(
                USER, ACTIVITY, "Museum",
                LocalDate.of(2027, 1, 12),
                LocalTime.of(15, 0),
                LocalTime.of(14, 0),
                "Ueno", ""
        ));

        assertEquals(
                "End time must be after start time.",
                f.presenter.errorMessage);

        assertEquals("Visit Temple",
                f.activities.findById(ACTIVITY).getName());
    }

    private static UpdateActivityInputData input(
            String userId, LocalDate date) {

        return new UpdateActivityInputData(
                userId, ACTIVITY, "Visit Museum",
                date,
                LocalTime.of(10, 0),
                LocalTime.of(12, 0),
                "Ueno",
                "Explore the museum"
        );
    }

    private static class Fixture {
        final InMemoryActivityDataAccessObject activities =
                new InMemoryActivityDataAccessObject();

        final InMemoryTripDataAccessObject trips =
                new InMemoryTripDataAccessObject();

        final TestPresenter presenter = new TestPresenter();

        final UpdateActivityInteractor interactor =
                new UpdateActivityInteractor(
                        activities, trips, presenter);

        Fixture() {
            trips.save(new Trip(
                    TRIP, USER, "Tokyo",
                    LocalDate.of(2027, 1, 10),
                    LocalDate.of(2027, 1, 15)
            ));

            activities.save(new Activity(
                    ACTIVITY, TRIP, "Visit Temple",
                    LocalDate.of(2027, 1, 10),
                    LocalTime.of(9, 0),
                    LocalTime.of(11, 0),
                    "Asakusa", ""
            ));
        }
    }

    private static class TestPresenter
            implements UpdateActivityOutputBoundary {

        String successMessage;
        String errorMessage;

        @Override
        public void prepareSuccessView(String message) {
            successMessage = message;
        }

        @Override
        public void prepareFailView(String message) {
            errorMessage = message;
        }
    }
}
