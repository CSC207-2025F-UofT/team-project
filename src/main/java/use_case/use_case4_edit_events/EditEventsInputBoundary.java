package use_case.use_case4_edit_events;

public interface EditEventsInputBoundary {
    void viewSchedule();
    void viewEvent(EditEventsInputData input);
    void editEvent(EditEventsInputData input);
    // void removeEvent(EditEventsInputData input);
}
