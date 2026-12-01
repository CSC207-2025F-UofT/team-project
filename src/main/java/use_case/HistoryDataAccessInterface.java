package use_case;

import entity.PantryEvent;

import java.time.LocalDate;
import java.util.List;

public interface HistoryDataAccessInterface {
    void record(PantryEvent event);

    /**
     * Returns events that occurred within the given date range, inclusive.
     */
    List<PantryEvent> getEvents(LocalDate from, LocalDate to);
}
