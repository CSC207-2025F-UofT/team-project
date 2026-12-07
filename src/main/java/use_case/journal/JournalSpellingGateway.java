package use_case.journal;

import java.io.IOException;
import java.util.List;

/** Provides spelling suggestions for a journal reflection. */
public interface JournalSpellingGateway {
  /**
   * Returns the possible spelling mistakes in the text, with suggested replacements.
   *
   * @throws IOException if the spell checker cannot be used
   */
  List<SpellingSuggestion> check(String reflection) throws IOException;
}
