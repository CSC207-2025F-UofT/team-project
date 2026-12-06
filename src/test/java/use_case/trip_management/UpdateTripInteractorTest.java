package use_case.trip_management;

import data_access.InMemoryTripDataAccessObject;
import entity.Trip;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

public class UpdateTripInteractorTest {

    @Test
    void testUpdateOwnTrip() {
        InMemoryTripDataAccessObject gateway =
                new InMemoryTripDataAccessObject();
        gateway.save(createTrip());

        TestPresenter presenter = new TestPresenter();
        UpdateTripInteractor interactor =
                new UpdateTripInteractor(gateway, presenter);

        interactor.execute(new UpdateTripInputData(
                "trip-001",
                "user-001",
                "Osaka",
                LocalDate.of(2027, 1, 12),
                LocalDate.of(2027, 1, 18)
        ));

        Trip updated = gateway.findById("trip-001");

        assertNotNull(updated);
        assertEquals("trip-001", updated.getTripId());
        assertEquals("user-001", updated.getUserId());
        assertEquals("Osaka", updated.getDestination());
        assertEquals(LocalDate.of(2027, 1, 12),
                updated.getStartDate());
        assertEquals(LocalDate.of(2027, 1, 18),
                updated.getEndDate());

        assertEquals("Trip updated successfully!",
                presenter.successMessage);
        assertNull(presenter.errorMessage);
    }

    @Test
    void testCannotEditAnotherUsersTrip() {
        InMemoryTripDataAccessObject gateway =
                new InMemoryTripDataAccessObject();
        gateway.save(createTrip());

        TestPresenter presenter = new TestPresenter();
        UpdateTripInteractor interactor =
                new UpdateTripInteractor(gateway, presenter);

        interactor.execute(new UpdateTripInputData(
                "trip-001",
                "user-002",
                "Paris",
                LocalDate.of(2027, 2, 1),
                LocalDate.of(2027, 2, 5)
        ));

        assertEquals("Tokyo",
                gateway.findById("trip-001").getDestination());
        assertNull(presenter.successMessage);
        assertEquals(
                "You cannot edit another user's trip.",
                presenter.errorMessage);
    }

    @Test
    void testInvalidDateRange() {
        InMemoryTripDataAccessObject gateway =
                new InMemoryTripDataAccessObject();
        gateway.save(createTrip());

        TestPresenter presenter = new TestPresenter();
        UpdateTripInteractor interactor =
                new UpdateTripInteractor(gateway, presenter);

        interactor.execute(new UpdateTripInputData(
                "trip-001",
                "user-001",
                "Osaka",
                LocalDate.of(2027, 1, 20),
                LocalDate.of(2027, 1, 10)
        ));

        assertEquals("Tokyo",
                gateway.findById("trip-001").getDestination());
        assertEquals(
                "End date cannot be before start date.",
                presenter.errorMessage);
        assertNull(presenter.successMessage);
    }

    @Test
    void testNonexistentTrip() {
        InMemoryTripDataAccessObject gateway =
                new InMemoryTripDataAccessObject();

        TestPresenter presenter = new TestPresenter();
        UpdateTripInteractor interactor =
                new UpdateTripInteractor(gateway, presenter);

        interactor.execute(new UpdateTripInputData(
                "missing-id",
                "user-001",
                "Osaka",
                LocalDate.of(2027, 1, 12),
                LocalDate.of(2027, 1, 18)
        ));

        assertNull(presenter.successMessage);
        assertEquals("Trip not found.",
                presenter.errorMessage);
    }

    @Test
    void testInvalidInput() {
        InMemoryTripDataAccessObject gateway =
                new InMemoryTripDataAccessObject();

        TestPresenter presenter = new TestPresenter();
        UpdateTripInteractor interactor =
                new UpdateTripInteractor(gateway, presenter);

        interactor.execute(null);

        assertNull(presenter.successMessage);
        assertEquals("Invalid trip information.",
                presenter.errorMessage);
    }

    private Trip createTrip() {
        return new Trip(
                "trip-001",
                "user-001",
                "Tokyo",
                LocalDate.of(2027, 1, 10),
                LocalDate.of(2027, 1, 15)
        );
    }

    private static class TestPresenter
            implements UpdateTripOutputBoundary {

        private String successMessage;
        private String errorMessage;

        @Override
        public void prepareSuccessView(String message) {
            successMessage = message;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            this.errorMessage = errorMessage;
        }
    }
}
