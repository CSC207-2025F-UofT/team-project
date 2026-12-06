package use_case.packing_checklist;

import data_access.InMemoryPackingDataAccessObject;
import data_access.InMemoryTripDataAccessObject;
import entity.PackingItem;
import entity.Trip;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

public class GetPackingItemsInteractorTest {

    @Test
    void testGetItemsForOwnTrip() {

        InMemoryTripDataAccessObject trips = createTrips();
        InMemoryPackingDataAccessObject packing =
                new InMemoryPackingDataAccessObject();

        packing.save(createItem(
                "item-001", "trip-001", "Passport"));

        packing.save(createItem(
                "item-002", "trip-001", "Charger"));

        packing.save(createItem(
                "item-003", "trip-002", "Clothes"));

        TestPresenter presenter = new TestPresenter();

        GetPackingItemsInteractor interactor =
                new GetPackingItemsInteractor(
                        packing, trips, presenter);

        interactor.execute(new GetPackingItemsInputData(
                "user-001", "trip-001"));

        assertNotNull(presenter.successData);
        assertNull(presenter.errorMessage);
        assertEquals(2,
                presenter.successData.getItems().size());

        assertTrue(presenter.successData.getItems().stream()
                .allMatch(item ->
                        item.getTripId().equals("trip-001")));
    }

    @Test
    void testCannotReadAnotherUsersTrip() {

        InMemoryTripDataAccessObject trips = createTrips();
        InMemoryPackingDataAccessObject packing =
                new InMemoryPackingDataAccessObject();

        TestPresenter presenter = new TestPresenter();

        GetPackingItemsInteractor interactor =
                new GetPackingItemsInteractor(
                        packing, trips, presenter);

        interactor.execute(new GetPackingItemsInputData(
                "user-002", "trip-001"));

        assertNull(presenter.successData);
        assertEquals(
                "You cannot access another user's trip.",
                presenter.errorMessage);
    }

    @Test
    void testMissingTrip() {

        InMemoryTripDataAccessObject trips = createTrips();
        InMemoryPackingDataAccessObject packing =
                new InMemoryPackingDataAccessObject();

        TestPresenter presenter = new TestPresenter();

        GetPackingItemsInteractor interactor =
                new GetPackingItemsInteractor(
                        packing, trips, presenter);

        interactor.execute(new GetPackingItemsInputData(
                "user-001", "missing-trip"));

        assertNull(presenter.successData);
        assertEquals("Trip not found.",
                presenter.errorMessage);
    }

    @Test
    void testEmptyChecklist() {

        InMemoryTripDataAccessObject trips = createTrips();
        InMemoryPackingDataAccessObject packing =
                new InMemoryPackingDataAccessObject();

        TestPresenter presenter = new TestPresenter();

        GetPackingItemsInteractor interactor =
                new GetPackingItemsInteractor(
                        packing, trips, presenter);

        interactor.execute(new GetPackingItemsInputData(
                "user-001", "trip-001"));

        assertNotNull(presenter.successData);
        assertTrue(presenter.successData
                .getItems().isEmpty());
    }

    private InMemoryTripDataAccessObject createTrips() {

        InMemoryTripDataAccessObject trips =
                new InMemoryTripDataAccessObject();

        trips.save(new Trip(
                "trip-001",
                "user-001",
                "Tokyo",
                LocalDate.of(2027, 1, 10),
                LocalDate.of(2027, 1, 15)
        ));

        trips.save(new Trip(
                "trip-002",
                "user-002",
                "Paris",
                LocalDate.of(2027, 2, 1),
                LocalDate.of(2027, 2, 5)
        ));

        return trips;
    }

    private PackingItem createItem(
            String itemId, String tripId, String name) {

        return new PackingItem(
                itemId, tripId, name, 1, false);
    }

    private static class TestPresenter
            implements GetPackingItemsOutputBoundary {

        private GetPackingItemsOutputData successData;
        private String errorMessage;

        @Override
        public void prepareSuccessView(
                GetPackingItemsOutputData outputData) {
            successData = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            this.errorMessage = errorMessage;
        }
    }
}
