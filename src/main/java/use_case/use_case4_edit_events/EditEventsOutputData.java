package use_case.use_case4_edit_events;

import java.util.List;

public class EditEventsOutputData {

    private final EventData event; // the event that was viewed or edited, null when only the schedule was viewed
    private final List<EventData> allEvents; // every block in the schedule, in time order

    public EditEventsOutputData(EventData event, List<EventData> allEvents) {
        this.event = event;
        this.allEvents = List.copyOf(allEvents);
    }

    // getters
    public EventData getEvent() {
        return event;
    }

    public List<EventData> getAllEvents() {
        return allEvents;
    }
}
