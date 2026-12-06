package use_case.packing_checklist;

import data_access.InMemoryPackingDataAccessObject;
import data_access.InMemoryTripDataAccessObject;
import entity.PackingItem;
import entity.Trip;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class CreatePackingItemInteractorTest {

    @Test
    void testCreatePackingItem() {

        InMemoryTripDataAccessObject trips = createTrips();
        InMemoryPackingDataAccessObject packing =
                new InMemoryPackingDataAccessObject();

        TestPresenter presenter = new TestPresenter();

        CreatePackingItemInteractor interactor =
                new CreatePackingItemInteractor(
                        packing, trips, presenter);

        interactor.execute(new CreatePackingItemInputData(
                "user-001", "trip-001", "Passport", 1
        ));

        assertNotNull(presenter.successData);
        assertNull(presenter.errorMessage);

        String itemId = presenter.successData.getItemId();
        PackingItem saved = packing.findById(itemId);

        assertNotNull(saved);
        assertEquals("trip-001", saved.getTripId());
        assertEquals("Passport", saved.getName());
        assertEquals(1, saved.getQuantity());
        assertFalse(saved.isPacked());
    }

    @Test
    void testCannotCreateItemForAnotherUser() {

        InMemoryTripDataAccessObject trips = createTrips();
        InMemoryPackingDataAccessObject packing =
                new InMemoryPackingDataAccessObject();

        TestPresenter presenter = new TestPresenter();

        CreatePackingItemInteractor interactor =
                new CreatePackingItemInteractor(
                        packing, trips, presenter);

        interactor.execute(new CreatePackingItemInputData(
                "user-002", "trip-001", "Passport", 1
        ));

        assertNull(presenter.successData);
        assertEquals(
                "You cannot modify another user's trip.",
                presenter.errorMessage);

        assertTrue(packing.findByTripId("trip-001").isEmpty());
    }

    @Test
    void testTripNotFound() {

        InMemoryTripDataAccessObject trips = createTrips();
        InMemoryPackingDataAccessObject packing =
                new InMemoryPackingDataAccessObject();

        TestPresenter presenter = new TestPresenter();

        CreatePackingItemInteractor interactor =
                new CreatePackingItemInteractor(
                        packing, trips, presenter);

        interactor.execute(new CreatePackingItemInputData(
                "user-001", "missing-trip", "Passport", 1
        ));

        assertNull(presenter.successData);
        assertEquals("Trip not found.", presenter.errorMessage);
    }

    @Test
    void testInvalidQuantity() {

        InMemoryTripDataAccessObject trips = createTrips();
        InMemoryPackingDataAccessObject packing =
                new InMemoryPackingDataAccessObject();

        TestPresenter presenter = new TestPresenter();

        CreatePackingItemInteractor interactor =
                new CreatePackingItemInteractor(
                        packing, trips, presenter);

        interactor.execute(new CreatePackingItemInputData(
                "user-001", "trip-001", "Passport", 0
        ));

        assertNull(presenter.successData);
        assertEquals(
                "Quantity must be greater than zero.",
                presenter.errorMessage);

        assertTrue(packing.findByTripId("trip-001").isEmpty());
    }

    @Test
    void testBlankItemName() {

        InMemoryTripDataAccessObject trips = createTrips();
        InMemoryPackingDataAccessObject packing =
                new InMemoryPackingDataAccessObject();

        TestPresenter presenter = new TestPresenter();

        CreatePackingItemInteractor interactor =
                new CreatePackingItemInteractor(
                        packing, trips, presenter);

        interactor.execute(new CreatePackingItemInputData(
                "user-001", "trip-001", "  ", 1
        ));

        assertNull(presenter.successData);
        assertEquals(
                "Item name cannot be empty.",
                presenter.errorMessage);
    }

    @Test
    void testCreatesUniqueItems() {

        InMemoryTripDataAccessObject trips = createTrips();
        InMemoryPackingDataAccessObject packing =
                new InMemoryPackingDataAccessObject();

        TestPresenter presenter = new TestPresenter();

        CreatePackingItemInteractor interactor =
                new CreatePackingItemInteractor(
                        packing, trips, presenter);

        CreatePackingItemInputData input =
                new CreatePackingItemInputData(
                        "user-001", "trip-001", "Charger", 1);

        interactor.execute(input);
        interactor.execute(input);

        List<PackingItem> items =
                packing.findByTripId("trip-001");

        assertEquals(2, items.size());
        assertNotEquals(
                items.get(0).getItemId(),
                items.get(1).getItemId());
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

        return trips;
    }

    private static class TestPresenter
            implements CreatePackingItemOutputBoundary {

        private CreatePackingItemOutputData successData;
        private String errorMessage;

        @Override
        public void prepareSuccessView(
                CreatePackingItemOutputData outputData) {
            successData = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            this.errorMessage = errorMessage;
        }
    }
}
