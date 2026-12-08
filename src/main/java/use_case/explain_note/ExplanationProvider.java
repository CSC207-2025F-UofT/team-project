package use_case.explain_note;

/** The selectable explanation back ends. The view only depends on this enum, never on
 * the concrete strategy classes in {@code data_access}. */
public enum ExplanationProvider {
  /** Offline canned explanation, always available and used as the fallback. */
  OFFLINE("Offline demo"),
  /** Google Gemini LLM. */
  GEMINI("Google Gemini"),
  /** Groq LLM (OpenAI-compatible API). */
  GROQ("Groq");

  /** Human-readable label shown in the UI selector. */
  private final String label;

  ExplanationProvider(final String displayLabel) {
    this.label = displayLabel;
  }

  /** @return the display label */
  public String getLabel() {
    return label;
  }
}
