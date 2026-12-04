package use_case.journal;

import entity.JournalEntry;
import java.io.IOException;
import java.util.Optional;

/** Persistence operations needed by the journal use case. */
public interface JournalEntryDataAccessInterface {
  /**
   * Finds the saved journal entry for a quest, or an empty result if there is none.
   *
   * @throws IOException if the saved entry cannot be read
   */
  Optional<JournalEntry> find(String questId) throws IOException;

  /**
   * Saves a journal entry, replacing any earlier entry for the same quest.
   *
   * @throws IOException if the entry cannot be written
   */
  void save(JournalEntry entry) throws IOException;
}
