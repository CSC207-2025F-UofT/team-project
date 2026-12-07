package use_case.trip_memories;

import data_access.InMemoryTripDataAccessObject;
import entity.JournalEntry;
import entity.Trip;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ViewTripMemoriesInteractorTest {
  private InMemoryTripDataAccessObject tripGateway;
  private FakeMemoriesGateway memoriesGateway;
  private TestPresenter presenter;
  private ViewTripMemoriesInteractor interactor;

  @BeforeEach
  void setUp() {
    tripGateway = new InMemoryTripDataAccessObject();
    memoriesGateway = new FakeMemoriesGateway();
    presenter = new TestPresenter();

    tripGateway.save(new Trip(
        "trip-1",
        "miki",
        "Tokyo",
        LocalDate.of(2026, 11, 10),
        LocalDate.of(2026, 11, 15)
    ));

    memoriesGateway.entries.add(
        new JournalEntry(
            "trip-1",
            LocalDate.of(2026, 11, 11),
            "Exploring Tokyo"
        )
    );

    interactor = new ViewTripMemoriesInteractor(
        tripGateway,
        memoriesGateway,
        presenter
    );
  }

  @Test
  void loadsMemoriesForOwnedTrip() {
    interactor.execute(
        new ViewTripMemoriesInputData(
            "miki", "trip-1"));

    assertNull(presenter.error);
    assertNotNull(presenter.data);
    assertEquals("Tokyo", presenter.data.getTrip().getDestination());
    assertEquals(1, presenter.data.getEntryCount());
    assertEquals("Exploring Tokyo",
        presenter.data.getEntries().get(0).getText());
  }

  @Test
  void rejectsAnotherUser() {
    interactor.execute(
        new ViewTripMemoriesInputData(
            "tommy", "trip-1"));

    assertEquals(
        "You cannot view another user's trip.",
        presenter.error);

    assertNull(presenter.data);

    // The gateway must never be queried
    // for an unauthorized trip.
    assertFalse(memoriesGateway.wasQueried);
  }

  @Test
  void rejectsUnknownTrip() {
    interactor.execute(
        new ViewTripMemoriesInputData(
            "miki", "missing-trip"));

    assertEquals("Trip not found.", presenter.error);
    assertNull(presenter.data);
    assertFalse(memoriesGateway.wasQueried);
  }

  @Test
  void rejectsMissingUser() {
    interactor.execute(
        new ViewTripMemoriesInputData(
            "", "trip-1"));

    assertNotNull(presenter.error);
    assertFalse(memoriesGateway.wasQueried);
  }

  @Test
  void supportsTripsWithoutMemories() {
    memoriesGateway.entries.clear();

    interactor.execute(
        new ViewTripMemoriesInputData(
            "miki", "trip-1"));

    assertNull(presenter.error);
    assertEquals(0, presenter.data.getEntryCount());
    assertEquals(0, presenter.data.getPhotoCount());
  }

  @Test
  void rejectsGatewayFailure() {
    memoriesGateway.shouldFail = true;

    interactor.execute(
        new ViewTripMemoriesInputData(
            "miki", "trip-1"));

    assertEquals(
        "Unable to load travel memories.",
        presenter.error);
    assertNull(presenter.data);
  }

  private static class FakeMemoriesGateway
      implements TripMemoriesGateway {

    List<JournalEntry> entries = new ArrayList<>();
    boolean wasQueried = false;
    boolean shouldFail = false;

    @Override
    public List<JournalEntry> findByTripId(String tripId) {
      wasQueried = true;

      if (shouldFail) {
        throw new IllegalStateException(
            "Simulated storage failure");
      }

      List<JournalEntry> result = new ArrayList<>();

      for (JournalEntry entry : entries) {
        if (tripId.equals(entry.getTripId())) {
          result.add(entry);
        }
      }
      return result;
    }
  }

  private static class TestPresenter
      implements ViewTripMemoriesOutputBoundary {

    ViewTripMemoriesOutputData data;
    String error;

    @Override
    public void prepareSuccessView(
        ViewTripMemoriesOutputData output) {
      data = output;
      error = null;
    }

    @Override
    public void prepareFailView(String message) {
      error = message;
      data = null;
    }
  }
}
