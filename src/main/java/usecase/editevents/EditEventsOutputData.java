package usecase.editevents;

import java.time.LocalTime;
import java.util.List;

/** The result of viewing or editing the schedule. */
public class EditEventsOutputData {

  // the event that was viewed or edited, null when only the schedule was viewed
  private final EventData event;
  private final List<EventData> allEvents; // every block in the schedule, in time order

  private final LocalTime dayStart; // when each day of the schedule begins
  private final LocalTime dayEnd; // when each day of the schedule ends

  /**
   * Creates the output data. The list is copied, so later changes to it have no effect.
   *
   * @param event the block that was viewed or edited, or null when only the schedule was viewed
   * @param allEvents every block in the schedule, in time order
   * @param dayStart when each day of the schedule begins
   * @param dayEnd when each day of the schedule ends
   */
  public EditEventsOutputData(
      EventData event, List<EventData> allEvents, LocalTime dayStart, LocalTime dayEnd) {
    this.event = event;
    this.allEvents = List.copyOf(allEvents);
    this.dayStart = dayStart;
    this.dayEnd = dayEnd;
  }

  // getters
  public EventData getEvent() {
    return event;
  }

  public List<EventData> getAllEvents() {
    return allEvents;
  }

  public LocalTime getDayStart() {
    return dayStart;
  }

  public LocalTime getDayEnd() {
    return dayEnd;
  }
}
