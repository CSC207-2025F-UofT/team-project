package use_case.journal;

import entity.JournalEntry;
import java.io.IOException;
import java.util.List;

/** Operations available to callers of the journal use case. */
public interface JournalEntryInputBoundary {
  /**
   * Returns the journal entry for a quest, or an empty one if nothing was saved yet.
   *
   * @throws IOException if the saved entry cannot be read
   */
  JournalEntry load(String questId) throws IOException;

  /**
   * Saves the reflection text and optional photo for a quest.
   *
   * @throws IOException if the entry cannot be written
   */
  void save(String questId, String entry, byte[] photo) throws IOException;

  /**
   * Returns spelling suggestions for the given reflection text.
   *
   * @throws IOException if the spell checker cannot be used
   */
  List<SpellingSuggestion> checkSpelling(String reflection) throws IOException;
}
