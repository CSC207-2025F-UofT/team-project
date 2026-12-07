package use_case.use_case4_edit_events;

import java.time.LocalTime;
import java.util.List;

public class EditEventsOutputData {

    private final EventData event; // the event that was viewed or edited, null when only the schedule was viewed
    private final List<EventData> allEvents; // every block in the schedule, in time order

    private final LocalTime dayStart; // when each day of the schedule begins
    private final LocalTime dayEnd;   // when each day of the schedule ends

    public EditEventsOutputData(EventData event, List<EventData> allEvents, LocalTime dayStart, LocalTime dayEnd) {
        this.event = event;
        this.allEvents = List.copyOf(allEvents);
        this.dayStart = dayStart;
        this.dayEnd = dayEnd;
    }

    // getters
    public EventData getEvent() {
        return event;
    }

    public List<EventData> getAllEvents() {
        return allEvents;
    }

    public LocalTime getDayStart() {
        return dayStart;
    }

    public LocalTime getDayEnd() {
        return dayEnd;
    }
}
