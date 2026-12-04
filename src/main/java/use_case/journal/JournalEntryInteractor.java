package use_case.journal;

import entity.JournalEntry;
import java.io.IOException;
import java.util.List;

/** Loads existing entries and saves edits for a quest. */
public final class JournalEntryInteractor implements JournalEntryInputBoundary {
  private final JournalEntryDataAccessInterface storage;
  private final JournalSpellingGateway spelling;

  /** Creates the interactor from journal storage and a spell checker. */
  public JournalEntryInteractor(JournalEntryDataAccessInterface storage,
      JournalSpellingGateway spelling) {
    this.storage = storage;
    this.spelling = spelling;
  }

  @Override
  public JournalEntry load(String questId) throws IOException {
    return storage.find(questId).orElseGet(() -> new JournalEntry(questId, "", null));
  }

  @Override
  public void save(String questId, String entry, byte[] photo) throws IOException {
    storage.save(new JournalEntry(questId, entry, photo));
  }

  @Override
  public List<SpellingSuggestion> checkSpelling(String reflection) throws IOException {
    return spelling.check(reflection);
  }
}
