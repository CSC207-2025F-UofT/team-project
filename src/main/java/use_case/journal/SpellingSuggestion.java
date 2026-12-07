package use_case.journal;

import java.util.List;

/** A misspelled range in the original reflection and its suggested replacements. */
public final class SpellingSuggestion {
  private final int start;
  private final int end;
  private final List<String> replacements;

  /** Creates a suggestion for the text between start (inclusive) and end (exclusive). */
  public SpellingSuggestion(int start, int end, List<String> replacements) {
    this.start = start;
    this.end = end;
    this.replacements = List.copyOf(replacements);
  }

  public int getStart() {
    return start;
  }

  public int getEnd() {
    return end;
  }

  public List<String> getReplacements() {
    return replacements;
  }
}
