package use_case.packing_progress;

import data_access.InMemoryPackingDataAccessObject;
import data_access.InMemoryTripDataAccessObject;
import entity.PackingItem;
import entity.Trip;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.packing_checklist.PackingGateway;
import use_case.trip_management.TripGateway;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class TogglePackingStatusInteractorTest {

  private PackingGateway packingGateway;
  private TripGateway tripGateway;
  private TestPresenter presenter;
  private TogglePackingStatusInteractor interactor;

  @BeforeEach
  void setUp() {

    packingGateway =
        new InMemoryPackingDataAccessObject();

    tripGateway =
        new InMemoryTripDataAccessObject();

    tripGateway.save(new Trip(
        "trip-1",
        "miki",
        "Tokyo",
        LocalDate.of(2027, 1, 10),
        LocalDate.of(2027, 1, 15)
    ));

    packingGateway.save(new PackingItem(
        "item-1",
        "trip-1",
        "Passport",
        1,
        false
    ));

    presenter = new TestPresenter();

    interactor = new TogglePackingStatusInteractor(
        packingGateway,
        tripGateway,
        presenter
    );
  }

  @Test
  void marksItemAsPacked() {

    interactor.execute(
        new TogglePackingStatusInputData(
            "miki", "item-1", true));

    assertTrue(
        packingGateway.findById("item-1").isPacked());

    assertNull(presenter.error);
    assertEquals(
        "Item marked as packed!",
        presenter.message);
  }

  @Test
  void marksItemAsUnpacked() {

    packingGateway.save(new PackingItem(
        "item-1",
        "trip-1",
        "Passport",
        1,
        true
    ));

    interactor.execute(
        new TogglePackingStatusInputData(
            "miki", "item-1", false));

    assertFalse(
        packingGateway.findById("item-1").isPacked());

    assertNull(presenter.error);
  }

  @Test
  void preservesItemDetails() {

    interactor.execute(
        new TogglePackingStatusInputData(
            "miki", "item-1", true));

    PackingItem saved =
        packingGateway.findById("item-1");

    assertEquals("item-1", saved.getItemId());
    assertEquals("trip-1", saved.getTripId());
    assertEquals("Passport", saved.getName());
    assertEquals(1, saved.getQuantity());
    assertTrue(saved.isPacked());
  }

  @Test
  void rejectsAnotherUser() {

    interactor.execute(
        new TogglePackingStatusInputData(
            "another-user", "item-1", true));

    assertFalse(
        packingGateway.findById("item-1").isPacked());

    assertNotNull(presenter.error);
  }

  @Test
  void rejectsMissingItem() {

    interactor.execute(
        new TogglePackingStatusInputData(
            "miki", "missing", true));

    assertEquals(
        "Packing item not found.",
        presenter.error);
  }

  @Test
  void rejectsInvalidUser() {

    interactor.execute(
        new TogglePackingStatusInputData(
            "", "item-1", true));

    assertNotNull(presenter.error);

    assertFalse(
        packingGateway.findById("item-1").isPacked());
  }

  @Test
  void rejectsMissingTrip() {

    packingGateway.save(new PackingItem(
        "orphan-item",
        "missing-trip",
        "Clothes",
        2,
        false
    ));

    interactor.execute(
        new TogglePackingStatusInputData(
            "miki", "orphan-item", true));

    assertEquals("Trip not found.", presenter.error);

    assertFalse(
        packingGateway.findById("orphan-item").isPacked());
  }

  private static class TestPresenter
      implements TogglePackingStatusOutputBoundary {

    String message;
    String error;

    @Override
    public void prepareSuccessView(String message) {
      this.message = message;
      this.error = null;
    }

    @Override
    public void prepareFailView(String error) {
      this.error = error;
      this.message = null;
    }
  }
}

