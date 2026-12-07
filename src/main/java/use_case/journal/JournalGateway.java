package use_case.journal;

import entity.JournalEntry;

import java.time.LocalDate;
import java.util.List;

/**
 * Stores journal entries. Shared by all the journal use cases.
 */
public interface JournalGateway {

    // Saves an entry, replacing the trip's existing entry for that date.
    void save(JournalEntry entry);

    JournalEntry findByTripAndDate(String tripId, LocalDate date);

    List<JournalEntry> findByTripId(String tripId);
}
