package interface_adapters.calendar;

import java.util.Set;

import entities.EventCategory;
import use_cases.add_event.AddEventInputBoundary;
import use_cases.add_event.AddEventInputData;
import use_cases.common.EventFields;
import use_cases.delete_event.DeleteEventInputBoundary;
import use_cases.delete_event.DeleteEventInputData;
import use_cases.edit_event.EditEventInputBoundary;
import use_cases.edit_event.EditEventInputData;
import use_cases.filter_events.FilterEventsInputBoundary;
import use_cases.filter_events.FilterEventsInputData;
import use_cases.load_calendar.LoadCalendarInputBoundary;

/** Routes calendar actions from the views to their use-case boundaries. */
public final class CalendarController {
    private final AddEventInputBoundary addEvent;
    private final EditEventInputBoundary editEvent;
    private final DeleteEventInputBoundary deleteEvent;
    private final LoadCalendarInputBoundary loadCalendar;
    private final FilterEventsInputBoundary filterEvents;

    /**
     * Creates the controller with the required use-case boundaries.
     */
    public CalendarController(AddEventInputBoundary addEvent,
                              EditEventInputBoundary editEvent,
                              DeleteEventInputBoundary deleteEvent,
                              LoadCalendarInputBoundary loadCalendar,
                              FilterEventsInputBoundary filterEvents) {
        this.addEvent = addEvent;
        this.editEvent = editEvent;
        this.deleteEvent = deleteEvent;
        this.loadCalendar = loadCalendar;
        this.filterEvents = filterEvents;
    }

    public void load() {
        loadCalendar.execute();
    }

    public void add(EventFields fields) {
        addEvent.execute(new AddEventInputData(fields));
    }

    public void edit(String eventId, EventFields fields) {
        editEvent.execute(new EditEventInputData(eventId, fields));
    }

    public void delete(String eventId) {
        deleteEvent.execute(new DeleteEventInputData(eventId));
    }

    public void filter(Set<String> visibleCourses, EventCategory category, String searchText) {
        filterEvents.execute(new FilterEventsInputData(visibleCourses, category, searchText));
    }
}
