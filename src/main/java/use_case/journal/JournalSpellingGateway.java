package use_case.journal;

import java.io.IOException;
import java.util.List;

/** Provides spelling suggestions for a journal reflection. */
public interface JournalSpellingGateway {
  List<SpellingSuggestion> check(String reflection) throws IOException;
}
