package interface_adapters.calendar;

import java.util.HashMap;
import java.util.Map;

/**
 * Holds the event counts needed by the month grid while it is being interacted with.
 * The persistence-backed calendar flow will supply stored events in the next phase.
 */
public class CalendarViewModel {
    private final Map<String, Integer> eventCounts = new HashMap<>();

    /**
     * Returns how many events are shown on a date.
     *
     * @param date ISO date
     * @return number of events
     */
    public int eventCount(String date) {
        return eventCounts.getOrDefault(date, 0);
    }

    /**
     * Adds one event count for a date.
     *
     * @param date ISO date
     */
    public void addEvent(String date) {
        eventCounts.merge(date, 1, Integer::sum);
    }

    /**
     * Removes one event count for a date, if present.
     *
     * @param date ISO date
     */
    public void removeEvent(String date) {
        eventCounts.computeIfPresent(date, (key, count) -> count > 1 ? count - 1 : null);
    }
}
