package use_case.packing_checklist;

import data_access.InMemoryPackingDataAccessObject;
import data_access.InMemoryTripDataAccessObject;
import entity.PackingItem;
import entity.Trip;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

public class DeletePackingItemInteractorTest {

    @Test
    void testDeleteOwnItem() {
        Fixture f = new Fixture();

        f.interactor.execute(new DeletePackingItemInputData(
                "user-001", "item-001"));

        assertNull(f.packing.findById("item-001"));
        assertEquals("Packing item deleted successfully!",
                f.presenter.successMessage);
    }

    @Test
    void testCannotDeleteOtherUsersItem() {
        Fixture f = new Fixture();

        f.interactor.execute(new DeletePackingItemInputData(
                "user-002", "item-001"));

        assertNotNull(f.packing.findById("item-001"));
        assertEquals(
                "You cannot modify another user's trip.",
                f.presenter.errorMessage);
    }

    @Test
    void testMissingItem() {
        Fixture f = new Fixture();

        f.interactor.execute(new DeletePackingItemInputData(
                "user-001", "missing"));

        assertEquals("Packing item not found.",
                f.presenter.errorMessage);
    }

    @Test
    void testInvalidInput() {
        Fixture f = new Fixture();

        f.interactor.execute(new DeletePackingItemInputData(
                "", "item-001"));

        assertNotNull(f.packing.findById("item-001"));
        assertEquals(
                "Invalid item or user information.",
                f.presenter.errorMessage);
    }

    private static class Fixture {
        final InMemoryPackingDataAccessObject packing =
                new InMemoryPackingDataAccessObject();
        final InMemoryTripDataAccessObject trips =
                new InMemoryTripDataAccessObject();
        final TestPresenter presenter = new TestPresenter();
        final DeletePackingItemInteractor interactor =
                new DeletePackingItemInteractor(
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
            implements DeletePackingItemOutputBoundary {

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
