package usecase.editevents;

public interface EditEventsInputBoundary {
  void viewSchedule();

  void viewEvent(EditEventsInputData input);

  void editEvent(EditEventsInputData input);
}
