package use_case.expire_food_event;

import entity.*;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for ExpireFoodEventInteractor, verifying that:
 * - Expired food events are removed from the active list.
 * - Non-expired food events remain in the active list.
 * - Food events with expiresAt == null are not removed from the active list.
 */

public class ExpireFoodEventInteractorTest {

  private static class FakeDataAccess
      implements ExpireFoodEventDataAccessInterface {
    private final List<FoodEvent> activeEvents;
    private final List<String> removedEventIds = new ArrayList<>();

    FakeDataAccess(List<FoodEvent> activeEvents) {
      this.activeEvents = activeEvents;
    }

    @Override
    public List<FoodEvent> getAllActiveEvents() {
      return activeEvents;
    }

    @Override
    public void removeFromActiveListings(String eventId) {
      removedEventIds.add(eventId);
    }
  }

  private static class FakePresenter
      implements ExpireFoodEventOutputBoundary {

    private boolean successCalled = false;

    @Override
    public void prepareSuccessView(ExpireFoodEventOutputData outputData) {
      successCalled = true;
    }
  }

  private FoodEvent createEvent(String id, LocalDateTime expiresAt) {
    return new FoodEvent(
        id,
        "Free Food",
        "Free food event",
        new Location(
            new Building("ba", "Bahen Centre", 43.6596, -79.3977),
            "2250"
        ),
        Set.of(FoodType.SNACK),
        Set.of(Subject.COMPUTER_SCIENCE),
        false,
        LocalDateTime.now().minusHours(1),
        expiresAt
    );
  }

  @Test
  void testExpiredEventIsRemoved() {
    FoodEvent expiredEvent =
        createEvent("001", LocalDateTime.now().minusMinutes(10));

    FakeDataAccess dataAccess =
        new FakeDataAccess(List.of(expiredEvent));
    FakePresenter presenter = new FakePresenter();

    ExpireFoodEventInteractor interactor =
        new ExpireFoodEventInteractor(dataAccess, presenter);

    interactor.execute(new ExpireFoodEventInputData());

    assertEquals(List.of("001"), dataAccess.removedEventIds);
    assertTrue(presenter.successCalled);
  }

  @Test
  void testUnexpiredEventIsNotRemoved() {
    FoodEvent activeEvent =
        createEvent("002", LocalDateTime.now().plusHours(1));

    FakeDataAccess dataAccess =
        new FakeDataAccess(List.of(activeEvent));
    FakePresenter presenter = new FakePresenter();

    ExpireFoodEventInteractor interactor =
        new ExpireFoodEventInteractor(dataAccess, presenter);

    interactor.execute(new ExpireFoodEventInputData());

    assertTrue(dataAccess.removedEventIds.isEmpty());
    assertTrue(presenter.successCalled);
  }

  @Test
  void testEventWithNullExpirationIsNotRemoved() {
    FoodEvent eventWithoutExpiration = createEvent("003", null);

    FakeDataAccess dataAccess =
        new FakeDataAccess(List.of(eventWithoutExpiration));
    FakePresenter presenter = new FakePresenter();

    ExpireFoodEventInteractor interactor =
        new ExpireFoodEventInteractor(dataAccess, presenter);

    interactor.execute(new ExpireFoodEventInputData());

    assertTrue(dataAccess.removedEventIds.isEmpty());
    assertTrue(presenter.successCalled);
  }
}

