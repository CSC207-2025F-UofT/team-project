package data_access;

import java.io.IOException;
import use_case.explain_note.ExplanationProvider;
import use_case.explain_note.ExplanationStrategy;

/**
 * Offline strategy that returns a canned explanation without any network call. It is
 * always available and is the fallback when no LLM API key is configured, so the demo and
 * tests work without internet access.
 */
public final class OfflineExplanationStrategy implements ExplanationStrategy {
  /** Maximum note characters echoed back in the canned message. */
  private static final int MAX_ECHO = 80;

  @Override
  public String explain(final String noteText, final String pageContext) throws IOException {
    final String echoed =
        noteText.length() > MAX_ECHO ? noteText.substring(0, MAX_ECHO) + "..." : noteText;
    final StringBuilder builder = new StringBuilder();
    builder.append("Offline demo explanation (no API key required). ");
    builder.append("Your note \"").append(echoed).append("\" would be sent to the selected LLM, ");
    if (pageContext == null || pageContext.isBlank()) {
      builder.append("using the surrounding page text as context.");
    } else {
      builder.append("along with the current page's text as context.");
    }
    return builder.toString();
  }

  @Override
  public ExplanationProvider provider() {
    return ExplanationProvider.OFFLINE;
  }
}
