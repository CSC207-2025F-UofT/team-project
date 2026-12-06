package use_case.activity_scheduling;

import data_access.InMemoryActivityDataAccessObject;
import data_access.InMemoryTripDataAccessObject;
import entity.Activity;
import entity.Trip;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.*;

public class DeleteActivityInteractorTest {

    private static final String USER = "user-001";
    private static final String TRIP = "trip-001";

    @Test
    void testDeleteOwnActivity() {
        Fixture f = new Fixture();

        f.interactor.execute(
                new DeleteActivityInputData(USER, "activity-001"));

        assertNull(f.activities.findById("activity-001"));
        assertEquals("Activity deleted successfully!",
                f.presenter.successMessage);
    }

    @Test
    void testCannotDeleteAnotherUsersActivity() {
        Fixture f = new Fixture();

        f.interactor.execute(
                new DeleteActivityInputData(
                        "user-002", "activity-001"));

        assertNotNull(
                f.activities.findById("activity-001"));

        assertEquals(
                "You cannot modify another user's trip.",
                f.presenter.errorMessage);
    }

    @Test
    void testMissingActivityRejected() {
        Fixture f = new Fixture();

        f.interactor.execute(
                new DeleteActivityInputData(USER, "missing"));

        assertEquals("Activity not found.",
                f.presenter.errorMessage);
    }

    @Test
    void testInvalidUserRejected() {
        Fixture f = new Fixture();

        f.interactor.execute(
                new DeleteActivityInputData("", "activity-001"));

        assertNotNull(
                f.activities.findById("activity-001"));

        assertEquals(
                "Invalid activity or user information.",
                f.presenter.errorMessage);
    }

    @Test
    void testOtherActivitiesUnaffected() {
        Fixture f = new Fixture();

        f.interactor.execute(
                new DeleteActivityInputData(USER, "activity-001"));

        assertNull(f.activities.findById("activity-001"));
        assertNotNull(f.activities.findById("activity-002"));
        assertEquals(1,
                f.activities.findByTripId(TRIP).size());
    }

    private static class Fixture {
        final InMemoryActivityDataAccessObject activities =
                new InMemoryActivityDataAccessObject();

        final InMemoryTripDataAccessObject trips =
                new InMemoryTripDataAccessObject();

        final TestPresenter presenter = new TestPresenter();

        final DeleteActivityInteractor interactor =
                new DeleteActivityInteractor(
                        activities, trips, presenter);

        Fixture() {
            trips.save(new Trip(
                    TRIP, USER, "Tokyo",
                    LocalDate.of(2027, 1, 10),
                    LocalDate.of(2027, 1, 15)
            ));

            activities.save(new Activity(
                    "activity-001", TRIP, "Temple",
                    LocalDate.of(2027, 1, 10),
                    LocalTime.of(9, 0),
                    LocalTime.of(11, 0),
                    "Asakusa", ""
            ));

            activities.save(new Activity(
                    "activity-002", TRIP, "Shopping",
                    LocalDate.of(2027, 1, 11),
                    LocalTime.of(14, 0),
                    LocalTime.of(16, 0),
                    "Ginza", ""
            ));
        }
    }

    private static class TestPresenter
            implements DeleteActivityOutputBoundary {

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
