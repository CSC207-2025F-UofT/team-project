package use_case.trip_memories;

import data_access.InMemoryTripDataAccessObject;
import entity.Trip;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ViewSavedTripsInteractorTest {
  private InMemoryTripDataAccessObject tripGateway;
  private TestPresenter presenter;
  private ViewSavedTripsInteractor interactor;

  private static final Clock FIXED_CLOCK = Clock.fixed(
      Instant.parse("2026-12-06T12:00:00Z"),
      ZoneOffset.UTC
  );

  @BeforeEach
  void setUp() {
    tripGateway = new InMemoryTripDataAccessObject();
    presenter = new TestPresenter();

    interactor = new ViewSavedTripsInteractor(
        tripGateway, presenter, FIXED_CLOCK);
  }

  private Trip trip(String id, String user,
                    String destination,
                    String start, String end) {
    return new Trip(
        id, user, destination,
        LocalDate.parse(start),
        LocalDate.parse(end)
    );
  }

  @Test
  void separatesUpcomingAndPastTrips() {
    tripGateway.save(trip(
        "past", "miki", "Tokyo",
        "2026-11-01", "2026-11-07"));

    tripGateway.save(trip(
        "future", "miki", "Vancouver",
        "2026-12-20", "2026-12-26"));

    tripGateway.save(trip(
        "active", "miki", "Montreal",
        "2026-12-04", "2026-12-10"));

    interactor.execute(new ViewSavedTripsInputData("miki"));

    assertNull(presenter.error);
    assertEquals(1, presenter.past.size());
    assertEquals(2, presenter.upcoming.size());
    assertEquals("Tokyo",
        presenter.past.get(0).getDestination());
  }

  @Test
  void sortsPastTripsNewestFirst() {
    tripGateway.save(trip(
        "old", "miki", "Paris",
        "2025-06-01", "2025-06-10"));

    tripGateway.save(trip(
        "recent", "miki", "Tokyo",
        "2026-11-01", "2026-11-07"));

    interactor.execute(new ViewSavedTripsInputData("miki"));

    assertEquals("Tokyo", presenter.past.get(0).getDestination());
    assertEquals("Paris", presenter.past.get(1).getDestination());
  }

  @Test
  void sortsUpcomingTripsEarliestFirst() {
    tripGateway.save(trip(
        "later", "miki", "London",
        "2027-03-01", "2027-03-10"));

    tripGateway.save(trip(
        "sooner", "miki", "Ottawa",
        "2026-12-20", "2026-12-23"));

    interactor.execute(new ViewSavedTripsInputData("miki"));

    assertEquals("Ottawa", presenter.upcoming.get(0).getDestination());
    assertEquals("London", presenter.upcoming.get(1).getDestination());
  }

  @Test
  void excludesOtherUsersTrips() {
    tripGateway.save(trip(
        "private", "tommy", "Beijing",
        "2026-11-01", "2026-11-05"));

    interactor.execute(new ViewSavedTripsInputData("miki"));

    assertTrue(presenter.past.isEmpty());
    assertTrue(presenter.upcoming.isEmpty());
  }

  @Test
  void rejectsMissingUser() {
    interactor.execute(
        new ViewSavedTripsInputData(""));

    assertEquals("Please log in first.", presenter.error);
  }

  private static class TestPresenter implements ViewSavedTripsOutputBoundary {
    List<Trip> upcoming = new ArrayList<>();
    List<Trip> past = new ArrayList<>();
    String error;

    @Override
    public void prepareSuccessView(
        List<Trip> upcomingTrips,
        List<Trip> pastTrips) {
      upcoming = upcomingTrips;
      past = pastTrips;
      error = null;
    }

    @Override
    public void prepareFailView(String message) {
      error = message;
    }
  }

}
