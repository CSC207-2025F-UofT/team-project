package use_case.explain_note;

import java.io.IOException;

/**
 * Strategy interface for explaining an annotation. Each concrete strategy (offline fake,
 * Gemini, Groq) implements the same contract, so the interactor and view are unchanged
 * when a provider is added or swapped at runtime.
 */
public interface ExplanationStrategy {
  /**
   * Explains a note, optionally using the text of the page it sits on as context.
   *
   * @param noteText the annotation text to explain
   * @param pageContext the extracted plain text of the current page, possibly empty
   * @return the explanation
   * @throws IOException if the remote service cannot be reached or returns an error
   * @throws InterruptedException if the request is interrupted while waiting
   */
  String explain(String noteText, String pageContext)
      throws IOException, InterruptedException;

  /**
   * @return which provider this strategy implements
   */
  ExplanationProvider provider();
}
