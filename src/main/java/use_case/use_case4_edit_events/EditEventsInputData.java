package use_case.use_case4_edit_events;

import java.time.DayOfWeek;
import java.time.LocalTime;

public class EditEventsInputData {
    private final String eventId;
    private final String title;
    private final String description;
    private final LocalTime time;
    private final DayOfWeek weekday;
    private final int durationMinutes;

    public EditEventsInputData(String eventId, String title, String description,
                               LocalTime time, DayOfWeek weekday, int durationMinutes) {
        this.eventId = eventId;
        this.title = title;
        this.description = description; // can be "" if user didn't input any description
        this.time = time; // start time of the event
        this.weekday = weekday;
        this.durationMinutes = durationMinutes;
    }

    // getters
    public String getEventId() {
        return eventId;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public LocalTime getTime() {
        return time;
    }

    public DayOfWeek getWeekday() {
        return weekday;
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }
}
