package use_case.journal;

import entity.JournalEntry;
import java.io.IOException;

/** Operations available to callers of the journal use case. */
public interface JournalEntryInputBoundary {
    JournalEntry load(String questId) throws IOException;

    void save(String questId, String entry, byte[] photo) throws IOException;
}
