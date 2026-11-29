package use_case.use_case4_edit_events;

public class EditEventsOutputData {

    private final EventData event; // the event that was viewed, or the event after it was edited

    public EditEventsOutputData(EventData event) {
        this.event = event;
    }

    // getter
    public EventData getEvent() {
        return event;
    }
}
