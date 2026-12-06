package use_case.packing_checklist;

import data_access.InMemoryPackingDataAccessObject;
import data_access.InMemoryTripDataAccessObject;
import entity.PackingItem;
import entity.Trip;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

public class UpdatePackingItemInteractorTest {

    @Test
    void testUpdatePreservesPackedStatus() {
        Fixture f = new Fixture();
        f.packing.save(new PackingItem(
                "item-001", "trip-001", "Passport", 1, true));

        f.interactor.execute(new UpdatePackingItemInputData(
                "user-001", "item-001", "Canadian Passport", 2));

        PackingItem updated = f.packing.findById("item-001");

        assertEquals("Canadian Passport", updated.getName());
        assertEquals(2, updated.getQuantity());
        assertEquals("trip-001", updated.getTripId());
        assertTrue(updated.isPacked());
        assertEquals("Packing item updated successfully!",
                f.presenter.successMessage);
    }

    @Test
    void testCannotUpdateOtherUsersItem() {
        Fixture f = new Fixture();

        f.interactor.execute(new UpdatePackingItemInputData(
                "user-002", "item-001", "Other", 2));

        assertEquals("Passport",
                f.packing.findById("item-001").getName());
        assertEquals(
                "You cannot modify another user's trip.",
                f.presenter.errorMessage);
    }

    @Test
    void testInvalidQuantityDoesNotOverwrite() {
        Fixture f = new Fixture();

        f.interactor.execute(new UpdatePackingItemInputData(
                "user-001", "item-001", "Passport", 0));

        assertEquals(1,
                f.packing.findById("item-001").getQuantity());
        assertEquals(
                "Quantity must be greater than zero.",
                f.presenter.errorMessage);
    }

    @Test
    void testMissingItem() {
        Fixture f = new Fixture();

        f.interactor.execute(new UpdatePackingItemInputData(
                "user-001", "missing", "Passport", 1));

        assertEquals("Packing item not found.",
                f.presenter.errorMessage);
    }

    private static class Fixture {
        final InMemoryPackingDataAccessObject packing =
                new InMemoryPackingDataAccessObject();
        final InMemoryTripDataAccessObject trips =
                new InMemoryTripDataAccessObject();
        final TestPresenter presenter = new TestPresenter();
        final UpdatePackingItemInteractor interactor =
                new UpdatePackingItemInteractor(
                        packing, trips, presenter);

        Fixture() {
            trips.save(new Trip(
                    "trip-001", "user-001", "Tokyo",
                    LocalDate.of(2027, 1, 10),
                    LocalDate.of(2027, 1, 15)));

            packing.save(new PackingItem(
                    "item-001", "trip-001",
                    "Passport", 1, false));
        }
    }

    private static class TestPresenter
            implements UpdatePackingItemOutputBoundary {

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
