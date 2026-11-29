package use_case.use_case4_edit_events;

import java.time.DayOfWeek;
import java.time.LocalTime;

// copy of an Event (or FocusBlock) object
// Used as a buffer for UC4, only used for presentation purposes in presenter and view
// Helps with loose coupling

public class EventData {
    private final String id;              // kept so the view can send it back for edit/delete
    private final String title;
    private final String description;     // "" if none
    private final LocalTime time;         // start time
    private final DayOfWeek weekday;
    private final int durationMinutes;

    public EventData(String id, String title, String description,
                     LocalTime time, DayOfWeek weekday, int durationMinutes) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.time = time;
        this.weekday = weekday;
        this.durationMinutes = durationMinutes;
    }

    // getters
    public String getId() {
        return id;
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
