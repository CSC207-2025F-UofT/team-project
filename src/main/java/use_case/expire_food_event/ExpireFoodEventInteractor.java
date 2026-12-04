package use_case.expire_food_event;

import entity.FoodEvent;

import java.time.LocalDateTime;
import java.util.List;
import java.time.Clock;

/**
 * Interactor responsible for removing expired food events from active listings.
 */
public class ExpireFoodEventInteractor implements ExpireFoodEventInputBoundary {

  private final ExpireFoodEventDataAccessInterface dataAccess;
  private final ExpireFoodEventOutputBoundary presenter;
  private final Clock clock;

  public ExpireFoodEventInteractor(
      ExpireFoodEventDataAccessInterface dataAccess,
      ExpireFoodEventOutputBoundary presenter) {
    this(dataAccess, presenter, Clock.systemDefaultZone());
  }

  public ExpireFoodEventInteractor(
      ExpireFoodEventDataAccessInterface dataAccess,
      ExpireFoodEventOutputBoundary presenter,
      Clock clock) {
    this.dataAccess = dataAccess;
    this.presenter = presenter;
    this.clock = clock;
  }

  @Override
  public void execute(ExpireFoodEventInputData inputData) {
    LocalDateTime now = LocalDateTime.now(clock);
    List<FoodEvent> activeEvents = dataAccess.getAllActiveEvents();

    for (FoodEvent event : activeEvents) {
      if (event.getExpiresAt() != null
          && !event.getExpiresAt().isAfter(now)) {
        dataAccess.removeFromActiveListings(event.getEventId());
      }
    }


    presenter.prepareSuccessView(new ExpireFoodEventOutputData());
  }
}
