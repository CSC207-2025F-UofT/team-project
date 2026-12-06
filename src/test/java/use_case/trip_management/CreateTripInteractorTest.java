package use_case.trip_management;

import data_access.InMemoryTripDataAccessObject;
import entity.Trip;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

public class CreateTripInteractorTest {

    @Test
    void testCreateValidTrip() {

        InMemoryTripDataAccessObject gateway =
                new InMemoryTripDataAccessObject();

        TestPresenter presenter = new TestPresenter();

        CreateTripInteractor interactor =
                new CreateTripInteractor(gateway, presenter);

        CreateTripInputData input = new CreateTripInputData(
                "user-001",
                "Tokyo",
                LocalDate.of(2027, 1, 10),
                LocalDate.of(2027, 1, 15)
        );

        interactor.execute(input);

        assertNotNull(presenter.successData);
        assertNull(presenter.errorMessage);

        String tripId = presenter.successData.getTripId();

        Trip savedTrip = gateway.findById(tripId);

        assertNotNull(savedTrip);
        assertEquals("Tokyo", savedTrip.getDestination());
        assertEquals("user-001", savedTrip.getUserId());
    }

    @Test
    void testInvalidDateRange() {

        InMemoryTripDataAccessObject gateway =
                new InMemoryTripDataAccessObject();

        TestPresenter presenter = new TestPresenter();

        CreateTripInteractor interactor =
                new CreateTripInteractor(gateway, presenter);

        CreateTripInputData input = new CreateTripInputData(
                "user-001",
                "Paris",
                LocalDate.of(2027, 2, 20),
                LocalDate.of(2027, 2, 10)
        );

        interactor.execute(input);

        assertNull(presenter.successData);
        assertEquals(
                "End date cannot be before start date.",
                presenter.errorMessage
        );
        assertTrue(gateway.findByUserId("user-001").isEmpty());
    }

    @Test
    void testEmptyDestination() {

        InMemoryTripDataAccessObject gateway =
                new InMemoryTripDataAccessObject();

        TestPresenter presenter = new TestPresenter();

        CreateTripInteractor interactor =
                new CreateTripInteractor(gateway, presenter);

        CreateTripInputData input = new CreateTripInputData(
                "user-001",
                "   ",
                LocalDate.of(2027, 3, 1),
                LocalDate.of(2027, 3, 5)
        );

        interactor.execute(input);

        assertNull(presenter.successData);
        assertEquals(
                "Destination cannot be empty.",
                presenter.errorMessage
        );
    }

    @Test
    void testNullInput() {

        InMemoryTripDataAccessObject gateway =
                new InMemoryTripDataAccessObject();

        TestPresenter presenter = new TestPresenter();

        CreateTripInteractor interactor =
                new CreateTripInteractor(gateway, presenter);

        interactor.execute(null);

        assertNull(presenter.successData);
        assertEquals(
                "Invalid trip information.",
                presenter.errorMessage
        );
    }

    private static class TestPresenter
            implements CreateTripOutputBoundary {

        private CreateTripOutputData successData;
        private String errorMessage;

        @Override
        public void prepareSuccessView(
                CreateTripOutputData outputData) {
            successData = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            this.errorMessage = errorMessage;
        }
    }
}
