package use_case.trip_management;

import data_access.InMemoryTripDataAccessObject;
import entity.Trip;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class GetTripsInteractorTest {
    private final RecordingPresenter presenter = new RecordingPresenter();
    private final InMemoryTripDataAccessObject gateway = new InMemoryTripDataAccessObject();

    @Test
    void presentsTripsForRequestedUser() {
        LocalDate date = LocalDate.of(2026, 12, 7);
        Trip requestedTrip = new Trip("trip-1", "user-1", "Toronto", date, date);
        gateway.save(requestedTrip);
        gateway.save(new Trip("trip-2", "user-2", "Ottawa", date, date));

        new GetTripsInteractor(gateway, presenter).execute("user-1");

        assertEquals(List.of(requestedTrip), presenter.trips);
        assertNull(presenter.error);
    }

    @Test
    void presentsEmptyListForUserWithoutTrips() {
        new GetTripsInteractor(gateway, presenter).execute("user-1");

        assertEquals(List.of(), presenter.trips);
        assertNull(presenter.error);
    }

    @Test
    void rejectsBlankUserIdBeforeCallingGateway() {
        TripGateway unusedGateway = new InMemoryTripDataAccessObject() {
            @Override
            public List<Trip> findByUserId(String userId) {
                return fail("Blank user ID must be rejected before calling the gateway");
            }
        };

        new GetTripsInteractor(unusedGateway, presenter).execute("  ");

        assertEquals("Invalid user ID.", presenter.error);
        assertNull(presenter.trips);
    }

    @Test
    void reportsGatewayFailure() {
        TripGateway failingGateway = new InMemoryTripDataAccessObject() {
            @Override
            public List<Trip> findByUserId(String userId) {
                throw new IllegalStateException("Storage unavailable");
            }
        };

        new GetTripsInteractor(failingGateway, presenter).execute("user-1");

        assertEquals("Unable to load trips.", presenter.error);
        assertNull(presenter.trips);
    }

    private static class RecordingPresenter implements GetTripsOutputBoundary {
        private List<Trip> trips;
        private String error;

        @Override
        public void prepareSuccessView(GetTripsOutputData outputData) {
            trips = outputData.getTrips();
        }

        @Override
        public void prepareFailView(String message) {
            error = message;
        }
    }
}
