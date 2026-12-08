package data_access;

import java.io.IOException;
import use_case.explain_note.ExplanationProvider;
import use_case.explain_note.ExplanationStrategy;

/**
 * Explanation strategy backed by Groq's OpenAI-compatible chat API. The API key is read
 * from {@code GROQ_API_KEY} (environment variable or the local, git-ignored .env file).
 */
public final class GroqExplanationStrategy extends LlmExplanationStrategy
    implements ExplanationStrategy {
  /** Chat-completions endpoint. */
  private static final String ENDPOINT = "https://api.groq.com/openai/v1/chat/completions";
  /** Free-tier chat model used for explanations. */
  private static final String MODEL = "openai/gpt-oss-120b";
  /** Environment variable holding the API key. */
  public static final String API_KEY_VARIABLE = "GROQ_API_KEY";

  @Override
  public String explain(final String noteText, final String pageContext)
      throws IOException, InterruptedException {
    final String apiKey = EnvLoader.get(API_KEY_VARIABLE);
    if (apiKey == null || apiKey.isBlank()) {
      throw new IOException(API_KEY_VARIABLE + " is not set. Add it to your .env file.");
    }
    final String prompt = buildPrompt(noteText, pageContext);
    final String body =
        "{\"model\":"
            + Json.quote(MODEL)
            + ",\"messages\":["
            + "{\"role\":\"system\",\"content\":"
            + Json.quote("You are a helpful study assistant.")
            + "},"
            + "{\"role\":\"user\",\"content\":"
            + Json.quote(prompt)
            + "}]}";
    final String response = post(ENDPOINT, "Bearer " + apiKey, body);
    final String content = Json.extractString(response, "content");
    if (content == null) {
      throw new IOException("Unexpected Groq response (no content field).");
    }
    return content;
  }

  @Override
  public ExplanationProvider provider() {
    return ExplanationProvider.GROQ;
  }
}
