package use_case.journal;

import entity.JournalEntry;
import java.io.IOException;
import java.util.Optional;

/** Persistence operations needed by the journal use case. */
public interface JournalEntryDataAccessInterface {
    Optional<JournalEntry> find(String questId) throws IOException;

    void save(JournalEntry entry) throws IOException;
}
