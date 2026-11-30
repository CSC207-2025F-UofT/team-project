package interface_adapters.use_case_4_edit_events;

// Packages the values into EditEventsInputData and passes them onto the interactor via EditEventsInputBoundary

import use_case.use_case4_edit_events.EditEventsInputBoundary;
import use_case.use_case4_edit_events.EditEventsInputData;

import java.time.DayOfWeek;
import java.time.LocalTime;

public class Controller {

    private final EditEventsInputBoundary interactor;

    public Controller(EditEventsInputBoundary interactor) {
        this.interactor = interactor;
    }

    // asks for every block in the schedule, used to draw the week
    public void viewSchedule() {
        interactor.viewSchedule();
    }

    // only the id matters when viewing, the other fields are not used
    public void viewEvent(String eventId) {
        interactor.viewEvent(new EditEventsInputData(eventId, null, null, null, null, 0));
    }

    public void editEvent(String eventId, String title, String description,
                          LocalTime time, DayOfWeek weekday, int durationMinutes) {
        interactor.editEvent(new EditEventsInputData(eventId, title, description, time, weekday, durationMinutes));
    }
}
