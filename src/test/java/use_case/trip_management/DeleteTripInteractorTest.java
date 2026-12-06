package use_case.trip_management;

import data_access.InMemoryTripDataAccessObject;
import entity.Trip;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

public class DeleteTripInteractorTest {

    @Test
    void testDeleteOwnTrip() {
        InMemoryTripDataAccessObject gateway =
                new InMemoryTripDataAccessObject();

        gateway.save(createTrip());

        TestPresenter presenter = new TestPresenter();

        DeleteTripInteractor interactor =
                new DeleteTripInteractor(gateway, presenter);

        interactor.execute(
                new DeleteTripInputData("trip-001", "user-001"));

        assertNull(gateway.findById("trip-001"));
        assertEquals(
                "Trip deleted successfully!",
                presenter.successMessage);
        assertNull(presenter.errorMessage);
    }

    @Test
    void testCannotDeleteAnotherUsersTrip() {
        InMemoryTripDataAccessObject gateway =
                new InMemoryTripDataAccessObject();

        gateway.save(createTrip());

        TestPresenter presenter = new TestPresenter();

        DeleteTripInteractor interactor =
                new DeleteTripInteractor(gateway, presenter);

        interactor.execute(
                new DeleteTripInputData("trip-001", "user-002"));

        assertNotNull(gateway.findById("trip-001"));
        assertNull(presenter.successMessage);
        assertEquals(
                "You cannot delete another user's trip.",
                presenter.errorMessage);
    }

    @Test
    void testDeleteNonexistentTrip() {
        InMemoryTripDataAccessObject gateway =
                new InMemoryTripDataAccessObject();

        TestPresenter presenter = new TestPresenter();

        DeleteTripInteractor interactor =
                new DeleteTripInteractor(gateway, presenter);

        interactor.execute(
                new DeleteTripInputData("missing-id", "user-001"));

        assertNull(presenter.successMessage);
        assertEquals("Trip not found.", presenter.errorMessage);
    }

    @Test
    void testInvalidInput() {
        InMemoryTripDataAccessObject gateway =
                new InMemoryTripDataAccessObject();

        TestPresenter presenter = new TestPresenter();

        DeleteTripInteractor interactor =
                new DeleteTripInteractor(gateway, presenter);

        interactor.execute(
                new DeleteTripInputData("", "user-001"));

        assertNull(presenter.successMessage);
        assertEquals(
                "Invalid trip information.",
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
            implements DeleteTripOutputBoundary {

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

