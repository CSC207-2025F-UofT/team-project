package interfaceadapters.editevents;

import java.time.DayOfWeek;
import java.time.LocalTime;
import usecase.editevents.EditEventsInputBoundary;
import usecase.editevents.EditEventsInputData;

/**
 * Turns the calendar screen's clicks and edits into calls to the view and edit schedule use case.
 *
 * <p>It packages the values into EditEventsInputData and passes them to the interactor through
 * EditEventsInputBoundary.
 */
public class Controller {

  private final EditEventsInputBoundary interactor;

  /**
   * Creates the controller.
   *
   * @param interactor the use case to call
   */
  public Controller(EditEventsInputBoundary interactor) {
    this.interactor = interactor;
  }

  /** Asks for every block in the schedule, used to draw the week. */
  public void viewSchedule() {
    interactor.viewSchedule();
  }

  /**
   * Shows one block's details. Only the id matters when viewing.
   *
   * @param eventId id of the block to show
   */
  public void viewEvent(String eventId) {
    interactor.viewEvent(new EditEventsInputData(eventId, null, null, null, null, 0));
  }

  /**
   * Changes a block's details.
   *
   * @param eventId id of the block to change
   * @param title the new title
   * @param description the new details
   * @param time the new start time
   * @param weekday the new day of the week
   * @param durationMinutes the new length in minutes
   */
  public void editEvent(
      String eventId,
      String title,
      String description,
      LocalTime time,
      DayOfWeek weekday,
      int durationMinutes) {
    interactor.editEvent(
        new EditEventsInputData(eventId, title, description, time, weekday, durationMinutes));
  }
}
