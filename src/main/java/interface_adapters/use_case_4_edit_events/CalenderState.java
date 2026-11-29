package interface_adapters.use_case_4_edit_events;

// What the calendar screen shows for the event being viewed or edited
// Only holds Strings and ints, so it does not depend on any other class

public class CalenderState {

    private final String eventId; // not shown, it is sent back to controller for edit
    private final String title;
    private final String description;
    private final String weekdayLabel;
    private final String timeLabel;
    private final String durationLabel;
    private final int durationMinutes;
    private final String error;

    public CalenderState(String eventId, String title, String description, String weekdayLabel,
                         String timeLabel, String durationLabel, int durationMinutes, String error) {
        this.eventId = eventId; // null if no event has been viewed yet
        this.title = title;
        this.description = description;
        this.weekdayLabel = weekdayLabel;
        this.timeLabel = timeLabel;
        this.durationLabel = durationLabel;
        this.durationMinutes = durationMinutes;
        this.error = error; // null if last action worked
    }

    // What screen shows before student has done anything
    public static CalenderState empty() {
        return new CalenderState(null, "", "", "", "", "", 0, null);
    }

    // creates a new object with values same as old CalenderState but with an errorMessage
    public CalenderState withError(String message) {
        return new CalenderState(eventId, title, description, weekdayLabel,
                timeLabel, durationLabel, durationMinutes, message);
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

    public String getWeekdayLabel() {
        return weekdayLabel;
    }

    public String getTimeLabel() {
        return timeLabel;
    }

    public String getDurationLabel() {
        return durationLabel;
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }

    // returns null if no error to show
    public String getError() {
        return error;
    }
}
