package use_case.export_journal;

import entity.JournalEntry;

import java.util.List;

/**
 * Storage the Export Trip Journal use case needs for journal entries.
 */
public interface ExportJournalDataAccessInterface {

    /**
     * Returns every journal entry of a trip, in no particular order.
     * @param tripId the trip
     * @return the trip's entries; empty if it has none
     */
    List<JournalEntry> getEntriesByTrip(String tripId);
}
