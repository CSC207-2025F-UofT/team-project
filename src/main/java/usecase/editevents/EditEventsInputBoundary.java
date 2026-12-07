package usecase.editevents;

/**
 * What viewing and editing the schedule (use case 4) can do. The controller calls these methods;
 * the interactor implements them.
 */
public interface EditEventsInputBoundary {
  /** Shows the whole schedule. */
  void viewSchedule();

  /**
   * Shows one block's details so the student can edit it.
   *
   * @param input holds the id of the block to show; the other fields are ignored
   */
  void viewEvent(EditEventsInputData input);

  /**
   * Changes a block's title, description, day, start time or length.
   *
   * @param input the block's id and its new details
   */
  void editEvent(EditEventsInputData input);
}
